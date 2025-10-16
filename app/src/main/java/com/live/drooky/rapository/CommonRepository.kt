package com.live.drooky.rapository


import android.app.Activity
import com.live.drooky.retrofit.ApiServiceInterface
import com.live.drooky.retrofit.Resource
import com.live.drop.retrofit.ResponseHandler
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject


class CommonRepository @Inject constructor(
    private val apiService: ApiServiceInterface,
    private val responseHandler: ResponseHandler
) {

    suspend fun login(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.logIn(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun signUp(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.signup(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun verifyOtp(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.verifyOtp(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun resendOtp(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.resendOtp(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun forgotPassword(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.forgotPassword(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun nearSuppliers(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.nearSuppliers(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getTermsCondition(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getTermsCondition())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getDataProtection(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getDataProtection())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getAddress(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getAddress())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun addAddress(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.addAddress(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun editAddress(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.editAddress(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun editProfile(map: HashMap<String, RequestBody>, image: MultipartBody.Part? = null, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.editProfile(map,image))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun impression( activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.impression())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun changePassword(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.changePassword(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun notificationEnable(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.notificationEnable(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun updateLocation(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.updateLocation(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getBookingDetail(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getBookingDetail(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getBookingHistory(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getBookingHistory(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun cancelBooking(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.cancelBooking(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun rateBooking(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.rateBooking(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun deleteAccount( activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.deleteAccount())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getMyJob(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getMyJob(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun logout( activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.logout())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getFilamentList( activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getFilamentList())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun calculateTime(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.calculateTime(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getPrice(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getPrice(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun createBooking(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.createBooking(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun stripePayment(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.stripePayment(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun validateVoucher(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.validateVoucher(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getCategory(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getCategoryList())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun libraryItems(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.libraryItems(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun libraryItemsUser(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.libraryItemsUser(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun likeLibrary(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.likeLibrary(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun libraryDetail(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.libraryDetail(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun addToCart(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.addToCart(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun deleteCart(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.deleteCart(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun clearCart(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.clearCart())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun cartListing(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.cartList())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun listLike(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.likeList())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun placeOrder(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.placeOrder(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun orderPayment(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.orderPayment(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun confirmOrder(map: HashMap<String, String>, activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.confirmOrder(map))
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

    suspend fun getKeys(activity: Activity): Resource<Any> {
        return try {
            responseHandler.handleResponse(apiService.getKeys())
        } catch (e: Exception) {
            responseHandler.handleException(e,activity)
        }
    }

}