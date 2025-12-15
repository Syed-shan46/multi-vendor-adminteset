package com.example.admintest.data.remote

import com.example.admintest.data.model.AddProductRequest
import com.example.admintest.data.model.AddRestaurantMenuRequest
import com.example.admintest.data.model.AuthResponse
import com.example.admintest.data.model.CategoryListResponse
import com.example.admintest.data.model.CreateOrderRequest
import com.example.admintest.data.model.LoginRequest
import com.example.admintest.data.model.ProductListResponse
import com.example.admintest.data.model.UpdateVendorProfileRequest
import com.example.admintest.data.model.RestaurantMenuResponse
import com.example.admintest.data.model.SendOtpRequest
import com.example.admintest.data.model.UpdateGroceryStatusRequest
import com.example.admintest.data.model.UpdateMenuStatusRequest
import com.example.admintest.data.model.VendorLocationRequest
import com.example.admintest.data.model.VendorProfileRequest
import com.example.admintest.data.model.VendorStatusResponse
import com.example.admintest.data.model.VendorTypeRequest
import com.example.admintest.data.model.VerifyOtpRequest
import com.example.admintest.data.model.OrderListResponse
import com.example.admintest.data.model.UpdateOrderStatusRequest
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- Auth ---
    @POST("auth/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<AuthResponse>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("vendor/status")
    suspend fun getVendorStatus(
        @Header("Authorization") token: String
    ): Response<VendorStatusResponse>

    @PUT("vendor/profile/update")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateVendorProfileRequest
    ): Response<VendorStatusResponse>

    // --- Vendor Setup ---
    @POST("vendor/create")
    suspend fun createVendor(
        @Header("Authorization") token: String, 
        @Body request: VendorTypeRequest
    ): Response<AuthResponse> // Re-using AuthResponse as generic response wrapper structure is similar

    @POST("vendor/profile")
    suspend fun createProfile(
        @Header("Authorization") token: String,
        @Body request: VendorProfileRequest
    ): Response<AuthResponse>

    @POST("vendor/location")
    suspend fun createLocation(
        @Header("Authorization") token: String,
        @Body request: VendorLocationRequest
    ): Response<AuthResponse>

    @POST("vendor/submit")
    suspend fun submitVendor(
        @Header("Authorization") token: String
    ): Response<AuthResponse>

    // --- Products ---
    @POST("grocery/product")
    suspend fun addGroceryProduct(
        @Header("Authorization") token: String,
        @Body request: AddProductRequest
    ): Response<AuthResponse>

    @GET("grocery/products/{vendorId}")
    suspend fun getGroceryProducts(@Path("vendorId") vendorId: String): Response<ProductListResponse>

    @PATCH("grocery/product/{productId}/status")
    suspend fun updateGroceryStatus(
        @Header("Authorization") token: String,
        @Path("productId") productId: String,
        @Body request: UpdateGroceryStatusRequest
    ): Response<AuthResponse>

    @PUT("grocery/product/{productId}")
    suspend fun updateGroceryProduct(
        @Header("Authorization") token: String,
        @Path("productId") productId: String,
        @Body request: AddProductRequest // Reusing AddProductRequest or create distinct if needed
    ): Response<AuthResponse>

    @DELETE("grocery/product/{productId}")
    suspend fun deleteGroceryProduct(
        @Header("Authorization") token: String,
        @Path("productId") productId: String
    ): Response<AuthResponse>

    @POST("restaurant/menu")
    suspend fun addRestaurantMenu(
        @Header("Authorization") token: String,
        @Body request: AddRestaurantMenuRequest
    ): Response<AuthResponse>

    @PATCH("restaurant/menu/{menuId}/status")
    suspend fun updateMenuStatus(
        @Header("Authorization") token: String,
        @Path("menuId") menuId: String,
        @Body request: UpdateMenuStatusRequest
    ): Response<AuthResponse>

    @PUT("restaurant/menu/{menuId}")
    suspend fun updateRestaurantMenu(
        @Header("Authorization") token: String,
        @Path("menuId") menuId: String,
        @Body request: AddRestaurantMenuRequest
    ): Response<AuthResponse>

    @DELETE("restaurant/menu/{menuId}")
    suspend fun deleteRestaurantMenu(
        @Header("Authorization") token: String,
        @Path("menuId") menuId: String
    ): Response<AuthResponse>

    @GET("restaurant/menu/{vendorId}")
    suspend fun getRestaurantMenu(@Path("vendorId") vendorId: String): Response<RestaurantMenuResponse>

    @GET("category/{vendorId}")
    suspend fun getCategories(@Path("vendorId") vendorId: String): Response<CategoryListResponse>

    // --- Orders ---
    @POST("order/create")
    suspend fun createOrder(
        @Header("Authorization") token: String,
        @Body request: CreateOrderRequest
    ): Response<AuthResponse>

    @GET("order/vendor")
    suspend fun getVendorOrders(
        @Header("Authorization") token: String
    ): Response<OrderListResponse>

    @PATCH("order/{id}/status")
    suspend fun updateOrderStatus(
        @Header("Authorization") token: String,
        @Path("id") orderId: String,
        @Body request: UpdateOrderStatusRequest
    ): Response<AuthResponse>
}
