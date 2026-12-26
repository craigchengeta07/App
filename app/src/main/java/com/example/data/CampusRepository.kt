package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

data class CartLine(
    val item: CampusData.MenuItem,
    val quantity: Int
) {
    val lineTotal: Double get() = item.priceUsd * quantity
}

data class OrderRecord(
    val orderId: String,
    val collectionPin: String,
    val outletId: String,
    val outletName: String,
    val items: List<CampusData.OrderLineItem>,
    val subtotal: Double,
    val convenienceFee: Double,
    val total: Double,
    val pickupTime: String,
    val paymentMethod: String,
    val customerName: String,
    val customerPhone: String,
    val note: String,
    val status: CampusData.OrderStatus,
    val createdAt: Long,
    val isSample: Boolean
) {
    val totalItemCount: Int get() = items.sumOf { it.quantity }
}

class CampusRepository(private val dao: CampusDao) {

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_SEEDED = "seeded_sample_orders_v1"
        private const val KEY_LAST_NAME = "last_customer_name"
        private const val KEY_LAST_PHONE = "last_customer_phone"
    }

    val cartLines: Flow<List<CartLine>> = dao.observeCartItems().map { entities ->
        entities.mapNotNull { entity ->
            CampusData.menuItemById(entity.menuItemId)?.let { item ->
                CartLine(item = item, quantity = entity.quantity)
            }
        }
    }

    val favoriteIds: Flow<Set<String>> = dao.observeFavorites().map { list ->
        list.map { it.menuItemId }.toSet()
    }

    val orders: Flow<List<OrderRecord>> = dao.observeOrders().map { entities ->
        entities.map { entity ->
            OrderRecord(
                orderId = entity.orderId,
                collectionPin = entity.collectionPin,
                outletId = entity.outletId,
                outletName = entity.outletName,
                items = decodeOrderItems(entity.itemsJson),
                subtotal = entity.subtotal,
                convenienceFee = entity.convenienceFee,
                total = entity.total,
                pickupTime = entity.pickupTime,
                paymentMethod = entity.paymentMethod,
                customerName = entity.customerName,
                customerPhone = entity.customerPhone,
                note = entity.note,
                status = CampusData.OrderStatus.fromIndex(entity.statusIndex),
                createdAt = entity.createdAt,
                isSample = entity.isSample
            )
        }
    }

    val isDarkMode: Flow<Boolean> = dao.observePref(KEY_DARK_MODE).map { it == "true" }
    val savedCustomerName: Flow<String> = dao.observePref(KEY_LAST_NAME).map { it.orEmpty() }
    val savedCustomerPhone: Flow<String> = dao.observePref(KEY_LAST_PHONE).map { it.orEmpty() }

    suspend fun seedInitialSampleOrdersIfNeeded() {
        if (dao.getPref(KEY_SEEDED) == "true") return
        val now = System.currentTimeMillis()
        CampusData.seededPastOrders.forEach { seed ->
            val subtotal = seed.items.sumOf { it.unitPrice * it.quantity }
            val fee = CampusData.CONVENIENCE_FEE
            dao.insertOrder(
                OrderEntity(
                    orderId = seed.orderId,
                    collectionPin = seed.collectionPin,
                    outletId = seed.outletId,
                    outletName = seed.outletName,
                    itemsJson = encodeOrderItems(seed.items),
                    subtotal = subtotal,
                    convenienceFee = fee,
                    total = subtotal + fee,
                    pickupTime = seed.pickupTime,
                    paymentMethod = seed.paymentMethod,
                    customerName = seed.customerName,
                    customerPhone = "",
                    note = "Sample order saved on device",
                    statusIndex = CampusData.OrderStatus.COLLECTED.index,
                    createdAt = now - (seed.hoursAgo * 3_600_000L),
                    isSample = true
                )
            )
        }
        dao.setPref(AppPrefEntity(KEY_SEEDED, "true"))
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dao.setPref(AppPrefEntity(KEY_DARK_MODE, enabled.toString()))
    }

    suspend fun addToCart(menuItemId: String, amount: Int = 1) {
        val existing = dao.getCartItem(menuItemId)
        val newQty = ((existing?.quantity ?: 0) + amount).coerceAtLeast(1)
        dao.upsertCartItem(
            CartItemEntity(
                menuItemId = menuItemId,
                quantity = newQty,
                addedAt = existing?.addedAt ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun updateCartQuantity(menuItemId: String, newQty: Int) {
        if (newQty <= 0) {
            dao.deleteCartItem(menuItemId)
        } else {
            val existing = dao.getCartItem(menuItemId)
            dao.upsertCartItem(
                CartItemEntity(
                    menuItemId = menuItemId,
                    quantity = newQty.coerceAtMost(25),
                    addedAt = existing?.addedAt ?: System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFromCart(menuItemId: String) {
        dao.deleteCartItem(menuItemId)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun toggleFavorite(menuItemId: String): Boolean {
        return if (dao.isFavorite(menuItemId)) {
            dao.deleteFavorite(menuItemId)
            false
        } else {
            dao.insertFavorite(FavoriteEntity(menuItemId = menuItemId))
            true
        }
    }

    suspend fun placeOrder(
        lines: List<CartLine>,
        pickupTime: String,
        paymentMethod: CampusData.PaymentMethod,
        customerName: String,
        customerPhone: String,
        note: String
    ): OrderRecord {
        val primaryOutletId = lines
            .groupBy { it.item.outletId }
            .maxByOrNull { (_, group) -> group.sumOf { it.quantity } }
            ?.key ?: CampusData.outlets.first().id

        val outletIds = lines.map { it.item.outletId }.distinct()
        val outletLabel = if (outletIds.size == 1) {
            CampusData.outletById(primaryOutletId)?.name ?: "Campus Outlet"
        } else {
            val names = outletIds.mapNotNull { CampusData.outletById(it)?.shortName }
            "Multi · ${names.joinToString(" & ")}"
        }

        val orderItems = lines.map {
            CampusData.OrderLineItem(
                menuItemId = it.item.id,
                name = it.item.name,
                unitPrice = it.item.priceUsd,
                quantity = it.quantity
            )
        }

        val subtotal = lines.sumOf { it.lineTotal }
        val fee = CampusData.CONVENIENCE_FEE
        val total = subtotal + fee
        val orderNum = Random.nextInt(3000, 9999)
        val pin = Random.nextInt(1000, 9999).toString()
        val orderId = "HIT-$orderNum"
        val now = System.currentTimeMillis()

        val entity = OrderEntity(
            orderId = orderId,
            collectionPin = pin,
            outletId = primaryOutletId,
            outletName = outletLabel,
            itemsJson = encodeOrderItems(orderItems),
            subtotal = subtotal,
            convenienceFee = fee,
            total = total,
            pickupTime = pickupTime,
            paymentMethod = paymentMethod.label,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            note = note.trim(),
            statusIndex = CampusData.OrderStatus.RECEIVED.index,
            createdAt = now,
            isSample = false
        )

        dao.insertOrder(entity)
        dao.setPref(AppPrefEntity(KEY_LAST_NAME, customerName.trim()))
        if (customerPhone.isNotBlank()) {
            dao.setPref(AppPrefEntity(KEY_LAST_PHONE, customerPhone.trim()))
        }
        dao.clearCart()

        return OrderRecord(
            orderId = orderId,
            collectionPin = pin,
            outletId = primaryOutletId,
            outletName = outletLabel,
            items = orderItems,
            subtotal = subtotal,
            convenienceFee = fee,
            total = total,
            pickupTime = pickupTime,
            paymentMethod = paymentMethod.label,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            note = note.trim(),
            status = CampusData.OrderStatus.RECEIVED,
            createdAt = now,
            isSample = false
        )
    }

    suspend fun advanceOrderStatus(order: OrderRecord) {
        val nextIndex = (order.status.index + 1).coerceAtMost(CampusData.OrderStatus.COLLECTED.index)
        if (nextIndex != order.status.index) {
            dao.updateOrderStatus(order.orderId, nextIndex)
        }
    }

    suspend fun reorderToCart(order: OrderRecord) {
        order.items.forEach { line ->
            if (CampusData.menuItemById(line.menuItemId) != null) {
                addToCart(line.menuItemId, line.quantity)
            }
        }
    }

    private fun encodeOrderItems(items: List<CampusData.OrderLineItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.menuItemId)
                    put("name", item.name)
                    put("price", item.unitPrice)
                    put("qty", item.quantity)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeOrderItems(json: String): List<CampusData.OrderLineItem> {
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        CampusData.OrderLineItem(
                            menuItemId = obj.optString("id"),
                            name = obj.optString("name"),
                            unitPrice = obj.optDouble("price", 0.0),
                            quantity = obj.optInt("qty", 1)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
