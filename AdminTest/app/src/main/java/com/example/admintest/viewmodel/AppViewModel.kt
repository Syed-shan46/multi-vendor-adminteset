package com.example.admintest.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.admintest.data.model.AddProductRequest
import com.example.admintest.data.model.AddRestaurantMenuRequest
import com.example.admintest.data.model.Category
import com.example.admintest.data.model.Product
import com.example.admintest.data.model.ProductItem
import com.example.admintest.data.model.RestaurantMenuItem
import com.example.admintest.data.model.SendOtpRequest
import com.example.admintest.data.model.UpdateGroceryStatusRequest
import com.example.admintest.data.model.UpdateMenuStatusRequest
import com.example.admintest.data.model.UpdateVendorProfileRequest
import com.example.admintest.data.model.UserData
import com.example.admintest.data.model.VendorDetails
import com.example.admintest.data.model.VendorLocationDetails
import com.example.admintest.data.model.VendorLocationRequest
import com.example.admintest.data.model.VendorProfileDetails
import com.example.admintest.data.model.VendorProfileRequest
import com.example.admintest.data.model.VendorTypeRequest
import com.example.admintest.data.model.VerifyOtpRequest
import com.example.admintest.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    // State
    var currentUser: UserData? by mutableStateOf(null)
    var authToken: String? by mutableStateOf(null)
    
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    
    // Vendor Details State
    var vendorDetails by mutableStateOf<VendorDetails?>(null)
    var vendorProfile by mutableStateOf<VendorProfileDetails?>(null)
    var vendorLocation by mutableStateOf<VendorLocationDetails?>(null)
    
    // Vendor Products
    var vendorProducts by mutableStateOf<List<ProductItem>>(emptyList()) // Changed to generic ProductItem
    
    // Categories
    var categories by mutableStateOf<List<Category>>(emptyList())

    private val sharedPreferences = application.getSharedPreferences("admin_app_prefs", Context.MODE_PRIVATE)

    init {
        loadUserSession()
    }

    private fun loadUserSession() {
        val token = sharedPreferences.getString("auth_token", null)
        if (token != null) {
            authToken = "Bearer $token"
            val id = sharedPreferences.getString("user_id", "") ?: ""
            val name = sharedPreferences.getString("user_name", "") ?: ""
            val mobile = sharedPreferences.getString("user_mobile", "") ?: ""
            val role = sharedPreferences.getString("user_role", "") ?: ""
            
            currentUser = UserData(
                _id = id,
                ownerName = name,
                mobile = mobile,
                role = role,
                token = token
            )
            // Restore vendor type if saved/needed or just fetch status on load?
            // Ideally we fetch status on startup or successful login
            checkVendorStatus { }
        }
    }

    private fun saveUserSession(user: UserData) {
        sharedPreferences.edit()
            .putString("auth_token", user.token)
            .putString("user_id", user._id)
            .putString("user_name", user.ownerName)
            .putString("user_mobile", user.mobile)
            .putString("user_role", user.role)
            .apply()
    }

    fun logout(onComplete: () -> Unit) {
        sharedPreferences.edit().clear().apply()
        currentUser = null
        authToken = null
        vendorDetails = null
        vendorProfile = null
        vendorLocation = null
        vendorProducts = emptyList()
        onComplete()
    }

    // --- Auth Actions ---

    fun sendOtp(mobile: String, isRegister: Boolean = false, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.api.sendOtp(SendOtpRequest(mobile, isRegister))
                if (response.isSuccessful) {
                    errorMessage = "OTP Sent to Console"
                    onSuccess?.invoke()
                } else {
                    errorMessage = response.errorBody()?.string()?.let {
                         if(it.contains("message")) it.substringAfter("message\":\"").substringBefore("\"") else "Failed to send OTP"
                    } ?: "Failed to send OTP"
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun verifyOtp(mobile: String, otp: String, role: String, ownerName: String? = null, isRegister: Boolean = false, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.api.verifyOtp(VerifyOtpRequest(mobile, otp, role, ownerName, isRegister))
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()!!.data!!
                    currentUser = data
                    authToken = "Bearer ${data.token}"
                    saveUserSession(data)
                    onSuccess()
                } else {
                    errorMessage = response.body()?.message ?: "Verification failed"
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    // --- Vendor Onboarding & Status ---

    fun checkVendorStatus(onResult: (Int) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.api.getVendorStatus(authToken!!)
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()!!.data
                    
                    // Store vendor details
                    vendorDetails = data.vendor
                    vendorProfile = data.profile
                    vendorLocation = data.location
                    
                    onResult(data.step)
                } else {
                     onResult(1) 
                }
            } catch (e: Exception) {
                errorMessage = "Status check failed: ${e.message}"
                onResult(1)
            } finally {
                isLoading = false
            }
        }
    }

    fun createVendor(type: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.api.createVendor(authToken!!, VendorTypeRequest(type))
                if (res.isSuccessful) onSuccess()
                else errorMessage = res.errorBody()?.string()
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun createVendorProfile(name: String, gst: String, desc: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.api.createProfile(authToken!!, VendorProfileRequest(name, "https://via.placeholder.com/150", gst, desc))
                if (res.isSuccessful) onSuccess()
                else errorMessage = res.body()?.message ?: "Failed"
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun createVendorLocation(address: String, pincode: String, radius: Int, openTime: String, closeTime: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Lat/Lng are mocked for now
                val res = RetrofitClient.api.createLocation(authToken!!, VendorLocationRequest(address, pincode, 17.3850, 78.4867, openTime, closeTime, radius, true))
                if (res.isSuccessful) onSuccess()
                else errorMessage = res.body()?.message ?: "Failed"
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun submitVendor(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.api.submitVendor(authToken!!)
                if (res.isSuccessful) onSuccess()
                else errorMessage = res.body()?.message ?: "Failed"
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    // --- Product Management (Grocery & Restaurant) ---

    fun addProduct(name: String, price: Double, category: String, extraInfo: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val type = vendorDetails?.businessType ?: "grocery" // Default
                val response = if (type == "restaurant") {
                    // Mapping for Restaurant: extraInfo = vegType (assumed for now or we update params)
                    // We need a better way to pass specific args. 
                    // Let's assume AddProductScreen handles this by check type and calling specific VM function? 
                    // OR we make this generic.
                    // Let's rely on specific functions called from UI. This is a generic stub fallback or for Grocery.
                    val req = AddProductRequest(name, category, price, extraInfo, "In Stock", "image_url")
                    RetrofitClient.api.addGroceryProduct(authToken!!, req)
                } else {
                    val req = AddProductRequest(name, category, price, extraInfo, "In Stock", "image_url")
                    RetrofitClient.api.addGroceryProduct(authToken!!, req)
                }
                
                if (response.isSuccessful) onSuccess()
                else errorMessage = response.body()?.message ?: "Failed from backend"
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    // Specific Add Functions
    fun addGroceryProduct(name: String, price: Double, category: String, quantity: String, onSuccess: () -> Unit) {
         viewModelScope.launch {
            isLoading = true
            try {
                val req = AddProductRequest(name, category, price, quantity, "In Stock", "https://via.placeholder.com/150")
                val res = RetrofitClient.api.addGroceryProduct(authToken!!, req)
                if (res.isSuccessful) {
                    fetchMyProducts()
                    onSuccess()
                }
                else errorMessage = res.body()?.message ?: "Failed"
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun addRestaurantMenuItem(itemName: String, price: Double, category: String, vegType: String, prepTime: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
             isLoading = true
             try {
                 val req = AddRestaurantMenuRequest(itemName, category, price, vegType, "Medium", prepTime, true)
                 val res = RetrofitClient.api.addRestaurantMenu(authToken!!, req)
                 if (res.isSuccessful) {
                     fetchMyProducts()
                     onSuccess()
                 }
                 else errorMessage = res.body()?.message ?: "Failed"
             } catch (e: Exception) {
                 errorMessage = e.message
             } finally {
                 isLoading = false
             }
         }
    }

    fun fetchMyProducts() {
        val vendorId = vendorDetails?._id ?: return
        val type = vendorDetails?.businessType ?: "grocery"
        
        viewModelScope.launch {
            isLoading = true
            try {
                if (type == "restaurant") {
                    val res = RetrofitClient.api.getRestaurantMenu(vendorId)
                    if (res.isSuccessful) {
                        vendorProducts = res.body()?.data ?: emptyList()
                    }
                } else {
                    val res = RetrofitClient.api.getGroceryProducts(vendorId)
                    if (res.isSuccessful) {
                        vendorProducts = res.body()?.data ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }
    
    fun fetchCategories() {
        val vendorId = vendorDetails?._id ?: return
        viewModelScope.launch {
            // isLoading = true // Optional: don't block whole UI for dropdown fetch
            try {
                val res = RetrofitClient.api.getCategories(vendorId)
                if (res.isSuccessful) {
                    categories = res.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                // Silent fail or log
            }
        }
    }
    
    fun toggleProductStatus(product: ProductItem) {
        val type = vendorDetails?.businessType ?: "grocery"
        val newValue = !product.isAvailable
        
        viewModelScope.launch {
             try {
                 val response = if(type == "restaurant") {
                    RetrofitClient.api.updateMenuStatus(authToken!!, product._id,
                        UpdateMenuStatusRequest(newValue))
                 } else {
                    RetrofitClient.api.updateGroceryStatus(authToken!!, product._id,
                        UpdateGroceryStatusRequest(if(newValue) "In Stock" else "Out of Stock"))
                 }
                 
                 if (response.isSuccessful) {
                     fetchMyProducts()
                 } else {
                     errorMessage = "Failed to update status"
                 }
             } catch (e: Exception) {
                 errorMessage = e.message
             }
        }
    }
    
    fun deleteProduct(product: ProductItem) {
        val type = vendorDetails?.businessType ?: "grocery"
        viewModelScope.launch {
            isLoading = true
            try {
                val response = if (type == "restaurant") {
                    RetrofitClient.api.deleteRestaurantMenu(authToken!!, product._id)
                } else {
                    RetrofitClient.api.deleteGroceryProduct(authToken!!, product._id)
                }
                
                if (response.isSuccessful) {
                    fetchMyProducts() // Refresh list
                } else {
                    errorMessage = response.body()?.message ?: "Failed to delete"
                }
            } catch (e: Exception) {
                errorMessage = "Error deleting: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Stub for Update - reused Add functions logic but PUT?
    // Actually we need separate update functions in VM if we want to call them from Edit Screen
    fun updateGroceryProduct(id: String, name: String, price: Double, category: String, quantity: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
             try {
                val req = AddProductRequest(name, category, price, quantity, "In Stock", "https://via.placeholder.com/150")
                val res = RetrofitClient.api.updateGroceryProduct(authToken!!, id, req)
                if (res.isSuccessful) {
                    fetchMyProducts()
                    onSuccess()
                }
                else errorMessage = res.body()?.message ?: "Failed"
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }
    
    fun updateRestaurantMenu(id: String, name: String, price: Double, category: String, vegType: String, prepTime: Int, onSuccess: () -> Unit) {
        val token = authToken ?: return
        viewModelScope.launch {
             isLoading = true
             try {
                 val req = AddRestaurantMenuRequest(name, category, price, vegType, "Medium", prepTime, true)
                 val res = RetrofitClient.api.updateRestaurantMenu(token, id, req)
                 if (res.isSuccessful && res.body()?.success == true) {
                     fetchMyProducts()
                     onSuccess()
                 }
                 else errorMessage = res.body()?.message ?: "Failed to update menu item"
             } catch (e: Exception) {
                 errorMessage = e.message
             } finally {
                 isLoading = false
             }
        }
    }

    fun updateProfile(businessName: String, description: String, openTime: String, closeTime: String, onSuccess: () -> Unit) {
        val token = authToken ?: return
        val req = UpdateVendorProfileRequest(businessName, description, openTime, closeTime)
        
        viewModelScope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.api.updateProfile(token, req)
                if (res.isSuccessful && res.body()?.success == true) {
                   onSuccess()
                   checkVendorStatus { } // Refresh profile data
                } else {
                    errorMessage = res.body()?.message ?: "Profile update failed"
                }
            } catch(e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    // --- Order Management ---
    var vendorOrders by mutableStateOf<List<com.example.admintest.data.model.Order>>(emptyList())

    fun fetchVendorOrders() {
        val token = authToken ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.api.getVendorOrders(token)
                if (res.isSuccessful && res.body()?.success == true) {
                    vendorOrders = res.body()?.data ?: emptyList()
                } else {
                    errorMessage = "Failed to fetch orders"
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String, reason: String? = null) {
        val token = authToken ?: return
        viewModelScope.launch {
             isLoading = true
             try {
                 val req = com.example.admintest.data.model.UpdateOrderStatusRequest(newStatus, reason)
                 val res = RetrofitClient.api.updateOrderStatus(token, orderId, req)
                 if (res.isSuccessful) {
                     fetchVendorOrders() // Refresh list
                 } else {
                     errorMessage = "Failed to update status"
                 }
             } catch (e: Exception) {
                 errorMessage = e.message
             } finally {
                 isLoading = false
             }
        }
    }
}
