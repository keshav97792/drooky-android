package com.live.drooky.retrofit

import com.live.drooky.model.BookingDetailResponse
import com.live.drooky.model.BookingHistoryResponse
import com.live.drooky.model.BookingResponse
import com.live.drooky.model.CalculateTimeResponse
import com.live.drooky.model.CalculaterPriceResponse
import com.live.drooky.model.CartListResponse
import com.live.drooky.model.CategoryResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.ContentResponse
import com.live.drooky.model.DiscountResponse
import com.live.drooky.model.EditProfileResponse
import com.live.drooky.model.FilamentListResponse
import com.live.drooky.model.ImpressionModel
import com.live.drooky.model.KeysResponse
import com.live.drooky.model.LibraryDetailResponse
import com.live.drooky.model.LibraryItemsResponse
import com.live.drooky.model.MyAddressResponse
import com.live.drooky.model.NearBySupplierResponse
import com.live.drooky.model.NewJobResponse
import com.live.drooky.model.OrderPaymentResponse
import com.live.drooky.model.PlaceOrderResponse
import com.live.drooky.model.ResentOtpResponse
import com.live.drooky.model.SignupResponse
import com.live.drooky.model.StripePaymentResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.QueryMap

interface ApiServiceInterface {

    @FormUrlEncoded
    @POST(ApiConstants.LOGIN)
    suspend fun logIn(@FieldMap map: HashMap<String, String>): SignupResponse

    @FormUrlEncoded
    @POST(ApiConstants.SIGNUP)
    suspend fun signup(@FieldMap map: HashMap<String, String>): SignupResponse

    @FormUrlEncoded
    @POST(ApiConstants.VERIFICATION)
    suspend fun verifyOtp(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.RESEND_OTP)
    suspend fun resendOtp(@FieldMap map: HashMap<String, String>): ResentOtpResponse

    @FormUrlEncoded
    @POST(ApiConstants.FORGOT_PASSWORD)
    suspend fun forgotPassword(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.NEARBY_SUPPLIERS)
    suspend fun nearSuppliers(@FieldMap map: HashMap<String, String>): NearBySupplierResponse

    @GET(ApiConstants.TERMS_CONDITION)
    suspend fun getTermsCondition(): ContentResponse

    @GET(ApiConstants.DATA_PROTECTION)
    suspend fun getDataProtection(): ContentResponse

    @GET(ApiConstants.GET_ADDRESS)
    suspend fun getAddress(): MyAddressResponse

    @FormUrlEncoded
    @POST(ApiConstants.ADD_ADDRESS)
    suspend fun addAddress(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.EDIT_ADDRESS)
    suspend fun editAddress(@FieldMap map: HashMap<String, String>): CommonResponse

    @Multipart
    @POST(ApiConstants.EDIT_PROFILE)
    suspend fun editProfile(@PartMap map: HashMap<String, RequestBody>, @Part image: MultipartBody.Part?): EditProfileResponse

    @GET(ApiConstants.IMPRESSION)
    suspend fun impression(): ImpressionModel

    @FormUrlEncoded
    @POST(ApiConstants.CHANGE_PASSWORD)
    suspend fun changePassword(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.EDIT_PROFILE)
    suspend fun notificationEnable(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.UPDATE_LOCATION)
    suspend fun updateLocation(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.BOOKING_BY_ID)
    suspend fun getBookingDetail(@FieldMap map: HashMap<String, String>): BookingDetailResponse

    @FormUrlEncoded
    @POST(ApiConstants.BOOKING_HISTORY)
    suspend fun getBookingHistory(@FieldMap map: HashMap<String, String>): BookingHistoryResponse

    @FormUrlEncoded
    @POST(ApiConstants.CANCEL_BOOKING)
    suspend fun cancelBooking(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.RATE_BOOKING)
    suspend fun rateBooking(@FieldMap map: HashMap<String, String>): CommonResponse

    @POST(ApiConstants.DELETE_ACCOUNT)
    suspend fun deleteAccount(): CommonResponse

    @POST(ApiConstants.LOGOUT)
    suspend fun logout(): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.GET_MY_JOBS)
    suspend fun getMyJob(@FieldMap map: HashMap<String, String>): NewJobResponse

    @GET(ApiConstants.FILAMENT_LIST)
    suspend fun getFilamentList(): FilamentListResponse

    @FormUrlEncoded
    @POST(ApiConstants.CALCULATE_TIME)
    suspend fun calculateTime(@FieldMap map: HashMap<String, String>): CalculateTimeResponse

    @FormUrlEncoded
    @POST(ApiConstants.GET_PRICE)
    suspend fun getPrice(@FieldMap map: HashMap<String, String>): CalculaterPriceResponse

    @FormUrlEncoded
    @POST(ApiConstants.CREATE_BOOKING)
    suspend fun createBooking(@FieldMap map: HashMap<String, String>): BookingResponse

    @FormUrlEncoded
    @POST(ApiConstants.STRIPE_PAYMENT_CREATE)
    suspend fun stripePayment(@FieldMap map: HashMap<String, String>): StripePaymentResponse

    @FormUrlEncoded
    @POST(ApiConstants.VALIDATE_VOUCHER)
    suspend fun validateVoucher(@FieldMap map: HashMap<String, String>): DiscountResponse

    @GET(ApiConstants.CATEGORY_LIST)
    suspend fun getCategoryList(): CategoryResponse

    @FormUrlEncoded
    @POST(ApiConstants.LIBRARY_ITEMS)
    suspend fun libraryItems(@FieldMap map: HashMap<String, String>): LibraryItemsResponse

    @FormUrlEncoded
    @POST(ApiConstants.LIBRARY_ITEMS_USER)
    suspend fun libraryItemsUser(@FieldMap map: HashMap<String, String>): LibraryItemsResponse

    @FormUrlEncoded
    @POST(ApiConstants.LIKE_LIBRARY)
    suspend fun likeLibrary(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.LIBRARY_DETAIL)
    suspend fun libraryDetail(@FieldMap map: HashMap<String, String>): LibraryDetailResponse

    @FormUrlEncoded
    @POST(ApiConstants.ADD_TO_CART)
    suspend fun addToCart(@FieldMap map: HashMap<String, String>): CommonResponse

    @FormUrlEncoded
    @POST(ApiConstants.DELETE_CART)
    suspend fun deleteCart(@FieldMap map: HashMap<String, String>): CommonResponse

    @POST(ApiConstants.CLEAR_CART)
    suspend fun clearCart(): CommonResponse

    @GET(ApiConstants.CART_LIST)
    suspend fun cartList(): CartListResponse

    @GET(ApiConstants.LIKE_LIST)
    suspend fun likeList(): LibraryItemsResponse

    @FormUrlEncoded
    @POST(ApiConstants.PLACE_ORDER)
    suspend fun placeOrder(@FieldMap map: HashMap<String, String>): PlaceOrderResponse

    @FormUrlEncoded
    @POST(ApiConstants.ORDER_PAYMENT)
    suspend fun orderPayment(@FieldMap map: HashMap<String, String>): OrderPaymentResponse

    @FormUrlEncoded
    @POST(ApiConstants.CONFIRM_ORDER)
    suspend fun confirmOrder(@FieldMap map: HashMap<String, String>): CommonResponse

    @GET(ApiConstants.GET_KEYS)
    suspend fun getKeys(): KeysResponse

}

