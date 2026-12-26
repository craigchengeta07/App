package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampusData
import com.example.data.CampusDatabase
import com.example.data.CampusRepository
import com.example.data.CartLine
import com.example.data.OrderRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CampusTab(val label: String) {
    HOME("Home"),
    MENU("Menu"),
    ORDERS("Orders"),
    ABOUT("About")
}

data class CheckoutFormState(
    val pickupTime: String = CampusData.pickupSlots.first(),
    val paymentMethod: CampusData.PaymentMethod = CampusData.PaymentMethod.ECOCASH,
    val customerName: String = "",
    val customerPhone: String = "",
    val note: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val isSubmitting: Boolean = false
)

data class ContactFormState(
    val name: String = "",
    val emailOrId: String = "",
    val subject: String = CampusData.contactSubjects.first(),
    val message: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val messageError: String? = null,
    val submittedConfirmation: String? = null
)

data class MenuFilterState(
    val searchQuery: String = "",
    val selectedOutletId: String? = null, // null = all outlets
    val selectedCategory: String = "All",
    val favoritesOnly: Boolean = false
)

data class UiBannerMessage(
    val text: String,
    val actionLabel: String? = null,
    val actionType: BannerAction = BannerAction.NONE
)

enum class BannerAction {
    NONE,
    OPEN_CART,
    OPEN_ORDERS
}

data class CampusUiState(
    val currentTab: CampusTab = CampusTab.HOME,
    val isCartOpen: Boolean = false,
    val isDarkMode: Boolean = false,
    val cartLines: List<CartLine> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val orders: List<OrderRecord> = emptyList(),
    val menuFilter: MenuFilterState = MenuFilterState(),
    val checkout: CheckoutFormState = CheckoutFormState(),
    val contact: ContactFormState = ContactFormState(),
    val isInitialized: Boolean = false
) {
    val cartItemCount: Int get() = cartLines.sumOf { it.quantity }
    val cartSubtotal: Double get() = cartLines.sumOf { it.lineTotal }
    val cartConvenienceFee: Double get() = if (cartLines.isEmpty()) 0.0 else CampusData.CONVENIENCE_FEE
    val cartTotal: Double get() = cartSubtotal + cartConvenienceFee

    val activeOrders: List<OrderRecord>
        get() = orders.filter { it.status != CampusData.OrderStatus.COLLECTED }

    val pastOrders: List<OrderRecord>
        get() = orders.filter { it.status == CampusData.OrderStatus.COLLECTED }

    val filteredMenuItems: List<CampusData.MenuItem>
        get() {
            val query = menuFilter.searchQuery.trim().lowercase()
            return CampusData.menuItems.filter { item ->
                val matchesOutlet = menuFilter.selectedOutletId == null || item.outletId == menuFilter.selectedOutletId
                val matchesFav = !menuFilter.favoritesOnly || favoriteIds.contains(item.id)
                val matchesCategory = menuFilter.selectedCategory == "All" || item.category == menuFilter.selectedCategory
                val outletName = CampusData.outletById(item.outletId)?.name?.lowercase().orEmpty()
                val matchesQuery = query.isEmpty() ||
                    item.name.lowercase().contains(query) ||
                    item.description.lowercase().contains(query) ||
                    item.category.lowercase().contains(query) ||
                    outletName.contains(query)
                matchesOutlet && matchesFav && matchesCategory && matchesQuery
            }
        }
}

class CampusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CampusRepository(
        CampusDatabase.getInstance(application).campusDao()
    )

    private val _currentTab = MutableStateFlow(CampusTab.HOME)
    private val _isCartOpen = MutableStateFlow(false)
    private val _menuFilter = MutableStateFlow(MenuFilterState())
    private val _checkout = MutableStateFlow(CheckoutFormState())
    private val _contact = MutableStateFlow(ContactFormState())
    private val _isInitialized = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiBannerMessage>(extraBufferCapacity = 4)
    val events: SharedFlow<UiBannerMessage> = _events.asSharedFlow()

    val uiState: StateFlow<CampusUiState> = combine(
        combine(_currentTab, _isCartOpen, repository.isDarkMode, _isInitialized) { tab, cart, dark, ready ->
            listOf(tab, cart, dark, ready)
        },
        combine(repository.cartLines, repository.favoriteIds, repository.orders) { cart, favs, orders ->
            Triple(cart, favs, orders)
        },
        combine(_menuFilter, _checkout, _contact) { filter, checkout, contact ->
            Triple(filter, checkout, contact)
        }
    ) { navTuple, dataTuple, formTuple ->
        CampusUiState(
            currentTab = navTuple[0] as CampusTab,
            isCartOpen = navTuple[1] as Boolean,
            isDarkMode = navTuple[2] as Boolean,
            isInitialized = navTuple[3] as Boolean,
            cartLines = dataTuple.first,
            favoriteIds = dataTuple.second,
            orders = dataTuple.third,
            menuFilter = formTuple.first,
            checkout = formTuple.second,
            contact = formTuple.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CampusUiState()
    )

    private var didHydrateContactPrefs = false

    init {
        viewModelScope.launch {
            repository.seedInitialSampleOrdersIfNeeded()
            _isInitialized.value = true
        }
        viewModelScope.launch {
            combine(repository.savedCustomerName, repository.savedCustomerPhone) { name, phone ->
                name to phone
            }.collect { (name, phone) ->
                if (!didHydrateContactPrefs && (name.isNotBlank() || phone.isNotBlank())) {
                    didHydrateContactPrefs = true
                    _checkout.update { current ->
                        current.copy(
                            customerName = if (current.customerName.isBlank()) name else current.customerName,
                            customerPhone = if (current.customerPhone.isBlank()) phone else current.customerPhone
                        )
                    }
                }
            }
        }
        // Automatically simulate order status transitions for active orders
        viewModelScope.launch {
            while (true) {
                delay(CampusData.AUTO_STATUS_INTERVAL_MS)
                val active = uiState.value.activeOrders
                if (active.isNotEmpty()) {
                    val now = System.currentTimeMillis()
                    active.forEach { order ->
                        val minElapsed = (order.status.index + 1) * CampusData.AUTO_STATUS_INTERVAL_MS
                        if (now - order.createdAt >= minElapsed - 1000L) {
                            repository.advanceOrderStatus(order)
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    // Navigation & Theme
    // ------------------------------------------------------------------------
    fun selectTab(tab: CampusTab) {
        _isCartOpen.value = false
        _currentTab.value = tab
    }

    fun openOutletMenu(outletId: String) {
        _menuFilter.value = MenuFilterState(selectedOutletId = outletId)
        _isCartOpen.value = false
        _currentTab.value = CampusTab.MENU
    }

    fun openMenuBrowseAll() {
        _menuFilter.value = MenuFilterState()
        _isCartOpen.value = false
        _currentTab.value = CampusTab.MENU
    }

    fun openCart() {
        _isCartOpen.value = true
    }

    fun closeCart() {
        _isCartOpen.value = false
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.setDarkMode(!uiState.value.isDarkMode)
        }
    }

    // ------------------------------------------------------------------------
    // Menu Filters
    // ------------------------------------------------------------------------
    fun updateSearchQuery(query: String) {
        _menuFilter.update { it.copy(searchQuery = query) }
    }

    fun selectOutletFilter(outletId: String?) {
        _menuFilter.update { it.copy(selectedOutletId = outletId) }
    }

    fun selectCategoryFilter(category: String) {
        _menuFilter.update { it.copy(selectedCategory = category, favoritesOnly = false) }
    }

    fun toggleFavoritesFilter() {
        _menuFilter.update {
            it.copy(
                favoritesOnly = !it.favoritesOnly,
                selectedCategory = if (!it.favoritesOnly) "All" else it.selectedCategory
            )
        }
    }

    fun clearMenuFilters() {
        _menuFilter.value = MenuFilterState()
    }

    // ------------------------------------------------------------------------
    // Cart & Favourites
    // ------------------------------------------------------------------------
    fun addToCart(item: CampusData.MenuItem, showBanner: Boolean = true) {
        viewModelScope.launch {
            repository.addToCart(item.id, 1)
            if (showBanner) {
                _events.emit(
                    UiBannerMessage(
                        text = "${item.name} added to cart",
                        actionLabel = "View Cart",
                        actionType = BannerAction.OPEN_CART
                    )
                )
            }
        }
    }

    fun updateQuantity(menuItemId: String, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(menuItemId, newQty)
        }
    }

    fun removeFromCart(menuItemId: String) {
        viewModelScope.launch {
            repository.removeFromCart(menuItemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun toggleFavorite(item: CampusData.MenuItem) {
        viewModelScope.launch {
            val saved = repository.toggleFavorite(item.id)
            _events.emit(
                UiBannerMessage(
                    text = if (saved) "Saved ${item.name} to favourites" else "Removed from favourites"
                )
            )
        }
    }

    // ------------------------------------------------------------------------
    // Checkout
    // ------------------------------------------------------------------------
    fun updatePickupTime(slot: String) {
        _checkout.update { it.copy(pickupTime = slot) }
    }

    fun selectPaymentMethod(method: CampusData.PaymentMethod) {
        _checkout.update { it.copy(paymentMethod = method, phoneError = null) }
    }

    fun updateCustomerName(name: String) {
        _checkout.update { it.copy(customerName = name, nameError = null) }
    }

    fun updateCustomerPhone(phone: String) {
        _checkout.update { it.copy(customerPhone = phone, phoneError = null) }
    }

    fun updateOrderNote(note: String) {
        _checkout.update { it.copy(note = note) }
    }

    fun submitOrder() {
        val currentCart = uiState.value.cartLines
        if (currentCart.isEmpty()) {
            viewModelScope.launch {
                _events.emit(UiBannerMessage("Your cart is empty. Add an item first."))
            }
            return
        }

        val form = _checkout.value
        val trimmedName = form.customerName.trim()
        val trimmedPhone = form.customerPhone.replace(" ", "").replace("-", "")

        val nameError = if (trimmedName.length < 2) {
            "Please enter your name or student ID for pickup."
        } else {
            null
        }

        val phoneError = if (form.paymentMethod.requiresPhone) {
            when {
                trimmedPhone.isBlank() -> "Enter your ${form.paymentMethod.label} number (e.g. 0771234567)."
                !Regex("^(07|\\+?2637)\\d{8}$").matches(trimmedPhone) ->
                    "Use a valid Zimbabwe mobile number (07X XXX XXXX)."
                else -> null
            }
        } else {
            null
        }

        if (nameError != null || phoneError != null) {
            _checkout.update { it.copy(nameError = nameError, phoneError = phoneError) }
            return
        }

        viewModelScope.launch {
            _checkout.update { it.copy(isSubmitting = true, nameError = null, phoneError = null) }
            delay(950L) // Brief simulated payment confirmation pause
            val placed = repository.placeOrder(
                lines = currentCart,
                pickupTime = form.pickupTime,
                paymentMethod = form.paymentMethod,
                customerName = trimmedName,
                customerPhone = form.customerPhone.trim(),
                note = form.note
            )
            _checkout.update {
                it.copy(
                    isSubmitting = false,
                    note = ""
                )
            }
            _isCartOpen.value = false
            _currentTab.value = CampusTab.ORDERS
            _events.emit(
                UiBannerMessage(
                    text = "Order ${placed.orderId} confirmed! PIN ${placed.collectionPin}"
                )
            )
        }
    }

    // ------------------------------------------------------------------------
    // Orders
    // ------------------------------------------------------------------------
    fun simulateAdvanceOrder(order: OrderRecord) {
        viewModelScope.launch {
            repository.advanceOrderStatus(order)
            val next = CampusData.OrderStatus.fromIndex(
                (order.status.index + 1).coerceAtMost(CampusData.OrderStatus.COLLECTED.index)
            )
            _events.emit(
                UiBannerMessage(text = "${order.orderId} is now ${next.label}")
            )
        }
    }

    fun reorder(order: OrderRecord) {
        viewModelScope.launch {
            repository.reorderToCart(order)
            _events.emit(
                UiBannerMessage(
                    text = "${order.orderId} items added back to cart",
                    actionLabel = "View Cart",
                    actionType = BannerAction.OPEN_CART
                )
            )
        }
    }

    // ------------------------------------------------------------------------
    // About Contact Form (on-screen confirmation only)
    // ------------------------------------------------------------------------
    fun updateContactName(name: String) {
        _contact.update { it.copy(name = name, nameError = null, submittedConfirmation = null) }
    }

    fun updateContactEmail(email: String) {
        _contact.update { it.copy(emailOrId = email, emailError = null, submittedConfirmation = null) }
    }

    fun updateContactSubject(subject: String) {
        _contact.update { it.copy(subject = subject, submittedConfirmation = null) }
    }

    fun updateContactMessage(message: String) {
        _contact.update { it.copy(message = message, messageError = null, submittedConfirmation = null) }
    }

    fun submitContactForm() {
        val form = _contact.value
        val nameErr = if (form.name.trim().length < 2) "Please enter your full name." else null
        val contactVal = form.emailOrId.trim()
        val emailErr = when {
            contactVal.isBlank() -> "Enter your HIT email (e.g. name@hit.ac.zw) or student ID."
            contactVal.contains("@") && !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(contactVal) ->
                "That email address looks incomplete."
            !contactVal.contains("@") && contactVal.length < 5 ->
                "Enter a valid email or HIT ID (at least 5 characters)."
            else -> null
        }
        val msgErr = if (form.message.trim().length < 8) {
            "Tell us a little more (at least 8 characters)."
        } else {
            null
        }

        if (nameErr != null || emailErr != null || msgErr != null) {
            _contact.update {
                it.copy(nameError = nameErr, emailError = emailErr, messageError = msgErr)
            }
            return
        }

        _contact.update {
            it.copy(
                name = "",
                emailOrId = "",
                message = "",
                nameError = null,
                emailError = null,
                messageError = null,
                submittedConfirmation =
                    "Thanks, ${form.name.trim()}! Your \"${form.subject}\" note was recorded on screen for this campus demo."
            )
        }
    }

    fun dismissContactConfirmation() {
        _contact.update { it.copy(submittedConfirmation = null) }
    }
}
