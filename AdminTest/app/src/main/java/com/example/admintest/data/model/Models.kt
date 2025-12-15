package com.example.admintest.data.model

// --- Auth Models ---
data class SendOtpRequest(
    val mobile: String,
    val isRegister: Boolean = false
)

data class VerifyOtpRequest(
    val mobile: String,
    val otp: String,
    val role: String? = null, // "vendor" or "user"
    val ownerName: String? = null,
    val isRegister: Boolean = false
)

data class LoginRequest(
    val mobile: String? = null,
    val email: String? = null,
    val password: String
)

data class Category(
    val _id: String,
    val name: String,
    val vendorId: String,
    val image: String?
)

data class CategoryListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Category>
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: UserData?
)

data class UserData(
    val _id: String,
    val ownerName: String,
    val mobile: String,
    val role: String,
    val token: String
)

// --- Vendor Models ---
data class VendorProfileRequest(
    val businessName: String,
    val businessLogo: String,
    val gstNumber: String,
    val description: String
)

data class UpdateVendorProfileRequest(
    val businessName: String,
    val description: String,
    val openingTime: String,
    val closingTime: String
)

data class VendorLocationRequest(
    val address: String,
    val pincode: String,
    val latitude: Double,
    val longitude: Double,
    val openingTime: String,
    val closingTime: String,
    val deliveryRadius: Int,
    val selfPickup: Boolean
)

data class VendorTypeRequest(
    val businessType: String // "grocery", "restaurant", "supermarket"
)

// --- Product Models ---
// --- Product & Menu Models ---
data class AddProductRequest(
    val name: String,
    val category: String,
    val price: Double,
    val quantity: String,
    val stockStatus: String,
    val image: String
)

data class AddRestaurantMenuRequest(
    val itemName: String,
    val category: String,
    val price: Double,
    val vegType: String,
    val spicyLevel: String,
    val preparationTime: Int,
    val available: Boolean
)

data class UpdateGroceryStatusRequest(
    val stockStatus: String // "In Stock" or "Out of Stock"
)

data class UpdateMenuStatusRequest(
    val available: Boolean
)

// Common UI Interface or Class
interface ProductItem {
    val _id: String
    val displayImage: String? // Grocery has image, Restaurant might not?
    val displayName: String
    val displayPrice: Double
    val displaySubtitle: String // Qty or Veg/NonVeg
    val isAvailable: Boolean // Computed property for UI toggle
}

data class Product(
    override val _id: String,
    val name: String,
    val price: Double,
    val image: String,
    val category: String,
    val stockStatus: String,
    val quantity: String? = null
) : ProductItem {
    override val displayImage: String get() = image
    override val displayName: String get() = name
    override val displayPrice: Double get() = price
    override val displaySubtitle: String get() = quantity ?: stockStatus
    override val isAvailable: Boolean get() = stockStatus == "In Stock"
}

data class RestaurantMenuItem(
    override val _id: String,
    val itemName: String,
    val price: Double,
    val category: String,
    val vegType: String,
    val spicyLevel: String,
    val preparationTime: Int,
    val available: Boolean
) : ProductItem {
    override val displayImage: String? get() = null // No image for menu yet
    override val displayName: String get() = itemName
    override val displayPrice: Double get() = price
    override val displaySubtitle: String get() = "$vegType • ${preparationTime}min"
    override val isAvailable: Boolean get() = available
}

data class ProductListResponse(
    val success: Boolean,
    val data: List<Product>
)

data class RestaurantMenuResponse(
    val success: Boolean,
    val data: List<RestaurantMenuItem>
)

// --- Order Models ---
data class CreateOrderRequest(
    val vendorId: String,
    val items: List<OrderItem>,
    val totalAmount: Double,
    val orderType: String
)

data class OrderItem(
    val productId: String,
    val name: String,
    val quantity: Int,
    val price: Double
)

data class OrderListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Order>
)

data class Order(
    val _id: String,
    val userId: String, // Or UserData if populated? Assuming ID for now
    val vendorId: String,
    val items: List<OrderItem>,
    val totalAmount: Double,
    val orderType: String,
    val status: String, // Pending, Accepted, etc.
    val createdAt: String,
    val cancellationReason: String? = null
)

data class UpdateOrderStatusRequest(
    val status: String,
    val cancellationReason: String? = null
)

// --- Validated Steps Model ---
data class VendorStatusResponse(
    val success: Boolean,
    val message: String,
    val data: VendorStatusData
)

data class VendorStatusData(
    val step: Int, // 1, 2, 3, 4, 5
    val message: String,
    val vendor: VendorDetails? = null,
    val profile: VendorProfileDetails? = null,
    val location: VendorLocationDetails? = null
)

data class VendorDetails(
    val _id: String,
    val vendorUserId: String,
    val businessType: String,
    val status: String
)

data class VendorProfileDetails(
    val businessName: String,
    val businessLogo: String,
    val gstNumber: String,
    val description: String
)

data class VendorLocationDetails(
    val address: String,
    val pincode: String,
    val openingTime: String,
    val closingTime: String
)
