package com.live.drooky.viewModel

import android.app.Activity
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.live.drooky.retrofit.Resource
import com.live.drooky.rapository.CommonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class HomeViewModel@Inject constructor(private val commonRepository: CommonRepository)
    : ViewModel() {

    fun login(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.login(map,activity)
            emit(response)
        }
    }

    fun signUp(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.signUp(map,activity)
            emit(response)
        }
    }

    fun verifyOtp(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.verifyOtp(map,activity)
            emit(response)
        }
    }

    fun resendOtp(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.resendOtp(map,activity)
            emit(response)
        }
    }

    fun forgotPassword(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.forgotPassword(map,activity)
            emit(response)
        }
    }

    fun nearSuppliers(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.nearSuppliers(map,activity)
            emit(response)
        }
    }


    fun getTermsCondition(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getTermsCondition(activity)
            emit(response)
        }
    }

    fun getDataProtection(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getDataProtection(activity)
            emit(response)
        }
    }

    fun getAddress(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getAddress(activity)
            emit(response)
        }
    }


    fun addAddress(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.addAddress(map,activity)
            emit(response)
        }
    }

    fun editAddress(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.editAddress(map,activity)
            emit(response)
        }
    }

    fun editProfile(map: HashMap<String, RequestBody>, image:MultipartBody.Part? = null, activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.editProfile(map,image,activity)
            emit(response)
        }
    }

    fun impression(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.impression(activity)
            emit(response)
        }
    }

    fun changePassword(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.changePassword(map,activity)
            emit(response)
        }
    }

    fun notificationEnable(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.notificationEnable(map,activity)
            emit(response)
        }
    }

    fun updateLocation(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.updateLocation(map,activity)
            emit(response)
        }
    }

    fun getBookingDetail(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getBookingDetail(map,activity)
            emit(response)
        }
    }

    fun getBookingHistory(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getBookingHistory(map,activity)
            emit(response)
        }
    }

    fun cancelBooking(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.cancelBooking(map,activity)
            emit(response)
        }
    }

    fun rateBooking(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.rateBooking(map,activity)
            emit(response)
        }
    }

    fun deleteAccount(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.deleteAccount(activity)
            emit(response)
        }
    }

    fun getMyJob(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getMyJob(map,activity)
            emit(response)
        }
    }

    fun logout(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.logout(activity)
            emit(response)
        }
    }


    fun getFilamentList(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getFilamentList(activity)
            emit(response)
        }
    }

    fun calculateTime(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.calculateTime(map,activity)
            emit(response)
        }
    }

    fun getPrice(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getPrice(map,activity)
            emit(response)
        }
    }

    fun createBooking(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.createBooking(map,activity)
            emit(response)
        }
    }

    fun stripePayment(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.stripePayment(map,activity)
            emit(response)
        }
    }

    fun validateVoucher(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.validateVoucher(map,activity)
            emit(response)
        }
    }

    fun getCategory(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getCategory(activity)
            emit(response)
        }
    }

    fun libraryItems(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.libraryItems(map,activity)
            emit(response)
        }
    }

    fun libraryItemsUser(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.libraryItemsUser(map,activity)
            emit(response)
        }
    }

    fun likeLibrary(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.likeLibrary(map,activity)
            emit(response)
        }
    }

    fun libraryDetail(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.libraryDetail(map,activity)
            emit(response)
        }
    }

    fun addToCart(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.addToCart(map,activity)
            emit(response)
        }
    }

    fun deleteCart(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.deleteCart(map,activity)
            emit(response)
        }
    }

    fun clearCart(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.clearCart(activity)
            emit(response)
        }
    }



    fun cartList(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.cartListing(activity)
            emit(response)
        }
    }

    fun listLike(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.listLike(activity)
            emit(response)
        }
    }

    fun placeOrder(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.placeOrder(map,activity)
            emit(response)
        }
    }

    fun orderPayment(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.orderPayment(map,activity)
            emit(response)
        }
    }

    fun confirmOrder(map: HashMap<String, String>,activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.confirmOrder(map,activity)
            emit(response)
        }
    }

    fun getKeys(activity: Activity): LiveData<Resource<Any>> {
        return liveData(Dispatchers.IO) {
            emit(Resource.loading(null))
            val response = commonRepository.getKeys(activity)
            emit(response)
        }
    }

}