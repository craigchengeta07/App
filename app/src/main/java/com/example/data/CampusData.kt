package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/**
 * ============================================================================
 *  CAMPUS ORDERING — SINGLE EDITABLE DATA FILE
 *  Edit outlets, menu items, specials, reviews, pickup slots, fees, and copy
 *  here to update the entire app without touching UI screens.
 * ============================================================================
 */
object CampusData {

    // ------------------------------------------------------------------------
    // BRAND & GENERAL SETTINGS
    // ------------------------------------------------------------------------
    const val APP_NAME = "Campus Ordering"
    const val INSTITUTION_NAME = "Harare Institute of Technology"
    const val INSTITUTION_SHORT = "HIT"
    const val CURRENCY_SYMBOL = "US$"
    const val CONVENIENCE_FEE = 0.10
    const val AUTO_STATUS_INTERVAL_MS = 8500L
    const val DEMO_NOTICE = "Simulated local prototype — no backend, all payments are simulated on your device."

    fun formatUsd(amount: Double): String {
        val safe = if (amount < 0.0) 0.0 else amount
        return "${CURRENCY_SYMBOL}${"%.2f".format(java.util.Locale.US, safe)}"
    }

    // ------------------------------------------------------------------------
    // OUTLETS (01, 02, 03)
    // ------------------------------------------------------------------------
    data class Outlet(
        val id: String,
        val indexLabel: String,
        val name: String,
        val shortName: String,
        val location: String,
        val waitMinutes: Int,
        val hours: String,
        val specialty: String,
        val statusLabel: String,
        val isOpen: Boolean = true,
        @DrawableRes val coverImageRes: Int
    )

    val outlets: List<Outlet> = listOf(
        Outlet(
            id = "mai_josh",
            indexLabel = "01",
            name = "Mai Josh Canteen",
            shortName = "Mai Josh",
            location = "Main Dining Hall · Central Spine",
            waitMinutes = 8,
            hours = "07:00 – 19:30",
            specialty = "Hot sadza meals, stews & daily plates",
            statusLabel = "Open now",
            isOpen = true,
            coverImageRes = R.drawable.img_food_sadza
        ),
        Outlet(
            id = "library_kiosk",
            indexLabel = "02",
            name = "Library Kiosk",
            shortName = "Library",
            location = "Ground Floor · Main Library",
            waitMinutes = 5,
            hours = "07:30 – 20:00",
            specialty = "Iced coffee, wraps, pastries & study snacks",
            statusLabel = "Fast pickup",
            isOpen = true,
            coverImageRes = R.drawable.img_food_coffee
        ),
        Outlet(
            id = "tuckshop",
            indexLabel = "03",
            name = "Tuckshop",
            shortName = "Tuckshop",
            location = "Student Union Courtyard",
            waitMinutes = 4,
            hours = "06:30 – 18:30",
            specialty = "Burgers, chips, pies & chilled drinks",
            statusLabel = "Short queue",
            isOpen = true,
            coverImageRes = R.drawable.img_food_burger
        )
    )

    fun outletById(id: String): Outlet? = outlets.firstOrNull { it.id == id }

    // ------------------------------------------------------------------------
    // TODAY'S SPECIALS TICKER
    // ------------------------------------------------------------------------
    data class TickerSpecial(
        val tag: String,
        val text: String,
        val priceLabel: String
    )

    val specialsTicker: List<TickerSpecial> = listOf(
        TickerSpecial("SPECIAL", "Mai Josh · Sadza & Quarter Chicken + Greens", "US$2.50"),
        TickerSpecial("COMBO", "Tuckshop · Crispy Chicken Burger & Fries", "US$3.00"),
        TickerSpecial("STUDY FUEL", "Library Kiosk · Iced Caramel Latte + Samosa", "US$2.00"),
        TickerSpecial("QUICK BITE", "Library Kiosk · Toasted Chicken Herb Wrap", "US$2.20"),
        TickerSpecial("MORNING", "Tuckshop · Warm Beef Pie & Mazoe Cup", "US$1.30"),
        TickerSpecial("VEGGIE", "Mai Josh · Sadza & Sugar Beans Stew", "US$1.50")
    )

    // ------------------------------------------------------------------------
    // MENU CATEGORIES & ITEMS
    // ------------------------------------------------------------------------
    val categories: List<String> = listOf(
        "All",
        "Meals",
        "Fast Food",
        "Snacks",
        "Drinks",
        "Bakery"
    )

    enum class VisualStyle {
        SADZA,
        BURGER,
        WRAP,
        COFFEE
    }

    data class MenuItem(
        val id: String,
        val outletId: String,
        val name: String,
        val description: String,
        val category: String,
        val priceUsd: Double,
        val prepMinutes: Int,
        val isPopular: Boolean = false,
        val isSpecial: Boolean = false,
        val badgeText: String? = null,
        @DrawableRes val imageRes: Int,
        val style: VisualStyle
    )

    val menuItems: List<MenuItem> = listOf(
        // --- Mai Josh Canteen ---
        MenuItem(
            id = "mj_sadza_chicken",
            outletId = "mai_josh",
            name = "Sadza & Quarter Chicken",
            description = "Flame-grilled quarter chicken served with warm sadza, tomato onion relish, and leafy covo greens.",
            category = "Meals",
            priceUsd = 2.50,
            prepMinutes = 8,
            isPopular = true,
            isSpecial = true,
            badgeText = "Chef special",
            imageRes = R.drawable.img_food_sadza,
            style = VisualStyle.SADZA
        ),
        MenuItem(
            id = "mj_sadza_beef",
            outletId = "mai_josh",
            name = "Sadza & Beef Stew",
            description = "Slow-simmered tender beef in rich gravy with thick sadza and fresh cabbage slaw.",
            category = "Meals",
            priceUsd = 2.75,
            prepMinutes = 9,
            isPopular = true,
            imageRes = R.drawable.img_food_sadza,
            style = VisualStyle.SADZA
        ),
        MenuItem(
            id = "mj_rice_chicken",
            outletId = "mai_josh",
            name = "Rice & Grilled Chicken",
            description = "Steamed long-grain rice topped with spiced chicken piece, gravy, and garden salad.",
            category = "Meals",
            priceUsd = 2.80,
            prepMinutes = 8,
            imageRes = R.drawable.img_food_sadza,
            style = VisualStyle.SADZA
        ),
        MenuItem(
            id = "mj_sadza_beans",
            outletId = "mai_josh",
            name = "Sadza & Sugar Beans",
            description = "Hearty budget-friendly classic with slow-cooked sugar beans and spiced leafy greens.",
            category = "Meals",
            priceUsd = 1.50,
            prepMinutes = 5,
            badgeText = "Value pick",
            imageRes = R.drawable.img_food_sadza,
            style = VisualStyle.SADZA
        ),
        MenuItem(
            id = "mj_rice_stew",
            outletId = "mai_josh",
            name = "Rice, Beef & Coleslaw",
            description = "Generous lecture-break lunch plate with seasoned rice, beef relish, and crisp coleslaw.",
            category = "Meals",
            priceUsd = 3.00,
            prepMinutes = 9,
            imageRes = R.drawable.img_food_sadza,
            style = VisualStyle.SADZA
        ),
        MenuItem(
            id = "mj_mazoe_orange",
            outletId = "mai_josh",
            name = "Chilled Mazoe Orange",
            description = "Ice-cold 500ml campus classic orange crush poured fresh on pickup.",
            category = "Drinks",
            priceUsd = 0.70,
            prepMinutes = 2,
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),

        // --- Library Kiosk ---
        MenuItem(
            id = "lk_iced_latte",
            outletId = "library_kiosk",
            name = "Iced Caramel Latte",
            description = "Double espresso poured over chilled milk, ice cubes, and a caramel drizzle.",
            category = "Drinks",
            priceUsd = 1.80,
            prepMinutes = 4,
            isPopular = true,
            isSpecial = true,
            badgeText = "Best seller",
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),
        MenuItem(
            id = "lk_chicken_wrap",
            outletId = "library_kiosk",
            name = "Toasted Chicken Herb Wrap",
            description = "Grilled chicken strips, avocado, crisp lettuce, and creamy herb dressing in a warm tortilla.",
            category = "Fast Food",
            priceUsd = 2.20,
            prepMinutes = 5,
            isPopular = true,
            isSpecial = true,
            badgeText = "Quick lunch",
            imageRes = R.drawable.img_food_wrap,
            style = VisualStyle.WRAP
        ),
        MenuItem(
            id = "lk_veggie_panini",
            outletId = "library_kiosk",
            name = "Avocado & Cheese Wrap",
            description = "Fresh avocado, tomato, cheddar, and peppery greens toasted until golden.",
            category = "Fast Food",
            priceUsd = 1.85,
            prepMinutes = 4,
            imageRes = R.drawable.img_food_wrap,
            style = VisualStyle.WRAP
        ),
        MenuItem(
            id = "lk_butter_croissant",
            outletId = "library_kiosk",
            name = "Flaky Butter Croissant",
            description = "Warm oven-baked golden croissant, crisp on the outside and soft inside.",
            category = "Bakery",
            priceUsd = 1.10,
            prepMinutes = 2,
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),
        MenuItem(
            id = "lk_cappuccino",
            outletId = "library_kiosk",
            name = "HIT Morning Cappuccino",
            description = "Balanced espresso with velvety steamed milk foam for early 08:00 lectures.",
            category = "Drinks",
            priceUsd = 1.50,
            prepMinutes = 3,
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),
        MenuItem(
            id = "lk_samosa_duo",
            outletId = "library_kiosk",
            name = "Spiced Samosa Duo",
            description = "Two crisp triangle pastries filled with savoury mince and herbs, served with dipping sauce.",
            category = "Snacks",
            priceUsd = 0.90,
            prepMinutes = 2,
            isPopular = true,
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),

        // --- Tuckshop ---
        MenuItem(
            id = "ts_chicken_burger",
            outletId = "tuckshop",
            name = "Crispy Chicken Burger",
            description = "Golden buttermilk chicken fillet, melted cheddar, lettuce, red onion, and spicy mayo on brioche.",
            category = "Fast Food",
            priceUsd = 2.40,
            prepMinutes = 6,
            isPopular = true,
            isSpecial = true,
            badgeText = "Student fave",
            imageRes = R.drawable.img_food_burger,
            style = VisualStyle.BURGER
        ),
        MenuItem(
            id = "ts_burger_combo",
            outletId = "tuckshop",
            name = "Burger & Fries Combo",
            description = "Crispy chicken burger paired with a regular kraft cup of seasoned golden fries.",
            category = "Fast Food",
            priceUsd = 3.00,
            prepMinutes = 7,
            isPopular = true,
            badgeText = "Save US$0.40",
            imageRes = R.drawable.img_food_burger,
            style = VisualStyle.BURGER
        ),
        MenuItem(
            id = "ts_seasoned_fries",
            outletId = "tuckshop",
            name = "Seasoned Campus Fries",
            description = "Crispy hand-cut potato chips tossed with paprika herb salt and tomato sauce.",
            category = "Snacks",
            priceUsd = 1.00,
            prepMinutes = 4,
            imageRes = R.drawable.img_food_burger,
            style = VisualStyle.BURGER
        ),
        MenuItem(
            id = "ts_beef_pie",
            outletId = "tuckshop",
            name = "Peppered Beef Pie",
            description = "Flaky puff-pastry pie packed with hot peppered steak filling straight from the warmer.",
            category = "Bakery",
            priceUsd = 1.00,
            prepMinutes = 2,
            badgeText = "Grab & go",
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),
        MenuItem(
            id = "ts_still_water",
            outletId = "tuckshop",
            name = "Chilled Still Water (500ml)",
            description = "Crisp ice-cold bottled mineral water ready to grab at the counter.",
            category = "Drinks",
            priceUsd = 0.50,
            prepMinutes = 1,
            imageRes = R.drawable.img_food_coffee,
            style = VisualStyle.COFFEE
        ),
        MenuItem(
            id = "ts_club_wrap",
            outletId = "tuckshop",
            name = "Spicy Chicken Wrap",
            description = "Toasted wrap stuffed with peri-peri chicken, shredded lettuce, cheese, and chilli mayo.",
            category = "Fast Food",
            priceUsd = 2.00,
            prepMinutes = 5,
            imageRes = R.drawable.img_food_wrap,
            style = VisualStyle.WRAP
        )
    )

    fun menuItemById(id: String): MenuItem? = menuItems.firstOrNull { it.id == id }

    // ------------------------------------------------------------------------
    // HOW IT WORKS (3 STEPS)
    // ------------------------------------------------------------------------
    data class StepItem(
        val number: String,
        val title: String,
        val description: String
    )

    val howItWorksSteps: List<StepItem> = listOf(
        StepItem(
            number = "01",
            title = "Pick your outlet & meal",
            description = "Browse Mai Josh Canteen, Library Kiosk, or Tuckshop menus right between lectures."
        ),
        StepItem(
            number = "02",
            title = "Choose pickup & pay",
            description = "Set your preferred collection window and simulate EcoCash, OneMoney, or cash on pickup."
        ),
        StepItem(
            number = "03",
            title = "Flash PIN, skip the line",
            description = "Walk straight to the fast-lane counter when Ready, show your QR or 4-digit PIN, and go."
        )
    )

    // ------------------------------------------------------------------------
    // SAMPLE STUDENT REVIEWS (EXPLICITLY LABELLED AS SAMPLE)
    // ------------------------------------------------------------------------
    data class StudentReview(
        val indexLabel: String,
        val quote: String,
        val studentName: String,
        val program: String,
        val rating: Int,
        val outletLabel: String
    )

    val sampleReviews: List<StudentReview> = listOf(
        StudentReview(
            indexLabel = "01",
            quote = "I order my sadza during the last ten minutes of Software Engineering and pick it up warm with zero queue.",
            studentName = "Tadiwa M.",
            program = "B.Tech Computer Science · Part 3",
            rating = 5,
            outletLabel = "Mai Josh Canteen"
        ),
        StudentReview(
            indexLabel = "02",
            quote = "The Library Kiosk iced latte and samosa combo saves every long study session before mid-semester tests.",
            studentName = "Ruvimbo K.",
            program = "B.Tech Pharmacy · Part 2",
            rating = 5,
            outletLabel = "Library Kiosk"
        ),
        StudentReview(
            indexLabel = "03",
            quote = "Having clear US$ pricing plus the tiny US$0.10 fee upfront makes splitting lunch with lab mates effortless.",
            studentName = "Farai N.",
            program = "Staff · Electronic Engineering",
            rating = 5,
            outletLabel = "Tuckshop"
        ),
        StudentReview(
            indexLabel = "04",
            quote = "One-tap reorder is my favourite part. My burger combo is in the cart in under two seconds.",
            studentName = "Nyasha C.",
            program = "B.Tech Information Security · Part 4",
            rating = 4,
            outletLabel = "Tuckshop"
        )
    )

    // ------------------------------------------------------------------------
    // CHECKOUT OPTIONS
    // ------------------------------------------------------------------------
    val pickupSlots: List<String> = listOf(
        "ASAP (~10 min)",
        "In 15 min",
        "In 30 min",
        "12:30 PM",
        "1:00 PM",
        "1:30 PM",
        "2:00 PM",
        "4:00 PM"
    )

    enum class PaymentMethod(
        val id: String,
        val label: String,
        val subtitle: String,
        val requiresPhone: Boolean
    ) {
        ECOCASH(
            id = "ecocash",
            label = "EcoCash",
            subtitle = "Simulated mobile money prompt",
            requiresPhone = true
        ),
        ONEMONEY(
            id = "onemoney",
            label = "OneMoney",
            subtitle = "Simulated NetOne wallet prompt",
            requiresPhone = true
        ),
        CASH(
            id = "cash",
            label = "Cash at pickup",
            subtitle = "Pay exact US$ at the express counter",
            requiresPhone = false
        )
    }

    // ------------------------------------------------------------------------
    // ORDER STATUSES
    // ------------------------------------------------------------------------
    enum class OrderStatus(
        val index: Int,
        val label: String,
        val shortNote: String
    ) {
        RECEIVED(0, "Received", "Outlet has logged your pre-order."),
        PREPARING(1, "Preparing", "Kitchen is plating your items fresh."),
        READY(2, "Ready", "Ready at the express pickup counter!"),
        COLLECTED(3, "Collected", "Picked up — enjoy your meal.");

        companion object {
            fun fromIndex(index: Int): OrderStatus =
                entries.firstOrNull { it.index == index } ?: RECEIVED
        }
    }

    // ------------------------------------------------------------------------
    // SEEDED SAMPLE ORDER HISTORY (persisted once on first launch)
    // ------------------------------------------------------------------------
    data class OrderLineItem(
        val menuItemId: String,
        val name: String,
        val unitPrice: Double,
        val quantity: Int
    )

    data class SeedOrder(
        val orderId: String,
        val collectionPin: String,
        val outletId: String,
        val outletName: String,
        val items: List<OrderLineItem>,
        val pickupTime: String,
        val paymentMethod: String,
        val customerName: String,
        val hoursAgo: Long
    )

    val seededPastOrders: List<SeedOrder> = listOf(
        SeedOrder(
            orderId = "HIT-2418",
            collectionPin = "4829",
            outletId = "mai_josh",
            outletName = "Mai Josh Canteen",
            items = listOf(
                OrderLineItem("mj_sadza_chicken", "Sadza & Quarter Chicken", 2.50, 1),
                OrderLineItem("mj_mazoe_orange", "Chilled Mazoe Orange", 0.70, 1)
            ),
            pickupTime = "1:00 PM",
            paymentMethod = "EcoCash",
            customerName = "Sample Student",
            hoursAgo = 26
        ),
        SeedOrder(
            orderId = "HIT-2391",
            collectionPin = "7154",
            outletId = "library_kiosk",
            outletName = "Library Kiosk",
            items = listOf(
                OrderLineItem("lk_iced_latte", "Iced Caramel Latte", 1.80, 1),
                OrderLineItem("lk_samosa_duo", "Spiced Samosa Duo", 0.90, 1)
            ),
            pickupTime = "10:15 AM",
            paymentMethod = "OneMoney",
            customerName = "Sample Student",
            hoursAgo = 52
        )
    )

    // ------------------------------------------------------------------------
    // ABOUT SCREEN CONTENT
    // ------------------------------------------------------------------------
    val aboutHeadlineLead = "Built for faster breaks at "
    val aboutHeadlineAccent = "HIT."
    val aboutPurpose =
        "Campus Ordering helps students, lecturers, and staff at Harare Institute of Technology " +
            "browse today's menus, pre-order meals from their phones, and skip crowded midday queues " +
            "at Mai Josh Canteen, Library Kiosk, and Tuckshop."

    data class BenefitItem(
        val indexLabel: String,
        val title: String,
        val body: String
    )

    val whyUseBenefits: List<BenefitItem> = listOf(
        BenefitItem(
            indexLabel = "01",
            title = "Beat the 1 PM rush",
            body = "Order before your lecture ends and collect hot food when it is already packed."
        ),
        BenefitItem(
            indexLabel = "02",
            title = "All three outlets, one app",
            body = "Compare live simulated wait times across Mai Josh Canteen, Library Kiosk, and Tuckshop."
        ),
        BenefitItem(
            indexLabel = "03",
            title = "Transparent US$ pricing",
            body = "Clear campus meal prices with a simple flat US$0.10 convenience fee per order."
        ),
        BenefitItem(
            indexLabel = "04",
            title = "Offline-friendly history",
            body = "Your cart, favourites, QR codes, and past orders stay saved right on your device."
        )
    )

    val contactSubjects: List<String> = listOf(
        "General feedback",
        "Outlet suggestion",
        "Menu correction",
        "App bug report"
    )
}
