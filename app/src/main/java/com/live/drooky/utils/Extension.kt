package com.live.drooky.utils

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Base64
import android.util.Log
import android.util.Patterns
import android.view.View
import androidx.annotation.RequiresApi
import androidx.appcompat.content.res.AppCompatResources
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.live.drooky.R
import com.live.drooky.model.LibraryDetailResponse
import com.tapadoo.alerter.Alerter
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun longToTime(milliSeconds: Long, format: String?): String? {
    val sdf = SimpleDateFormat(format, Locale.getDefault())
    return sdf.format(Date(milliSeconds))
}

fun convertTime24To12(time24: String): String? {
    val inputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val date: Date? = inputFormat.parse(time24)
    return date?.let { outputFormat.format(it) }
}

fun isNonStlImage(file: LibraryDetailResponse.Body.Folder.File): Boolean {
    val mime = file.mime_type?.lowercase() ?: ""
    val key  = file.storage_key?.lowercase() ?: ""

    if (mime == "model/stl" || key.endsWith(".stl")) return false

    if (mime.startsWith("image/")) return true

    return key.endsWith(".jpg") || key.endsWith(".jpeg") ||
            key.endsWith(".png") || key.endsWith(".webp") ||
            key.endsWith(".gif") || key.endsWith(".bmp") ||
            key.endsWith(".svg")
}

fun prepareFilePart(partName: String?, file: File): MultipartBody.Part {

    var mediaType: MediaType? = null
    mediaType = if (file.endsWith("png")) {
        "image/png".toMediaTypeOrNull()
    } else {
        "image/jpeg".toMediaTypeOrNull()
    }

    val requestBody = RequestBody.create(
        mediaType, file
    )

    return MultipartBody.Part.createFormData(partName.toString(), file.name, requestBody)
}

fun formatMinutesToHoursAndMinutes(timeString: String): String {
    return try {
        val totalMinutes = timeString.toInt()
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        "${hours}h ${minutes}m"
    } catch (e: Exception) {
        "Invalid time"
    }
}

fun formatIsoDateToReadable(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // ISO date is in UTC

        val outputFormat = SimpleDateFormat("MMM dd yyyy", Locale.ENGLISH)
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: return "Invalid date")
    } catch (e: Exception) {
        "Invalid date"
    }
}

fun formatToGrams(valueString: String): String {
    return try {
        val value = valueString.toDouble() // Convert String to Double
        String.format("%.2f", value) + "g"
    } catch (e: Exception) {
        "Invalid value"
    }
}
fun formatCountSafe(count: Long?): String {
    return try {
        if (count == null) return "0"
        when {
            count < 1_000 -> count.toString()
            count < 1_000_000 -> "${count / 1_000}${if (count % 1_000 >= 100) ".${(count % 1_000) / 100}" else ""}k"
            count < 1_000_000_000 -> "${count / 1_000_000}${if (count % 1_000_000 >= 100_000) ".${(count % 1_000_000) / 100_000}" else ""}M"
            else -> "${count / 1_000_000_000}${if (count % 1_000_000_000 >= 100_000_000) ".${(count % 1_000_000_000) / 100_000_000}" else ""}B"
        }
    } catch (e: Exception) {
        e.printStackTrace()
        "0" // fallback value
    }
}

fun View.visible() {
    this.visibility = View.VISIBLE
}

fun View.gone() {
    this.visibility = View.GONE
}

fun showErrorAlert(context: Activity, msg: String) {
    Alerter.create(context)
        .setTitleAppearance(R.style.AlertTextAppearanceTitle)
        .setText(msg)
        .setTextAppearance(R.style.AlertTextAppearanceText)
        .setBackgroundColorRes(R.color.red)
        .show()
}


fun showMessageAlert(context: Activity, msg: String) {
    Alerter.create(context)
        .setTitleAppearance(R.style.AlertTextAppearanceTitle)
        .setText(msg)
        .hideIcon()
        .setTextAppearance(R.style.AlertTextAppearanceText)
        .setBackgroundColorRes(R.color.app_color)
        .show()
}

fun isValidEmail(email: String): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

fun getLocation(activity: Activity, latLng: LatLng): String {
    var address = ""
    try {
        val geocoder = Geocoder(activity, Locale.getDefault())
        val addresses: List<Address>? =
            geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)

        addresses?.let {
            if (it.isNotEmpty()) {
                val localAdminArea = addresses[0].subLocality ?: ""
                val city = addresses[0].locality ?: ""
                val state = addresses[0].adminArea ?: ""
                val country = addresses[0].countryName ?: ""

                val parts = listOf(localAdminArea, city, state, country)
                address = parts.filter { it.isNotBlank() }.joinToString(", ")
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return address
}

fun getLocationZip(activity: Activity, latLng: LatLng): String {
    val addresses: List<Address>
    var zipCode = ""
    try {
        val geocoder = Geocoder(activity, Locale.getDefault())

        addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)!!

        if (addresses.isNotEmpty()) {
            zipCode = addresses[0].postalCode ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return zipCode
}

fun getLocationCity(activity: Activity, latLng: LatLng): String {
    val addresses: List<Address>
    var city = ""
    try {
        val geocoder = Geocoder(activity, Locale.getDefault())

        addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)!!

        if (addresses.isNotEmpty()) {
            city = addresses[0].locality ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return city
}

fun getState(activity: Activity, latLng: LatLng): String {
    val addresses: List<Address>
    var state = ""
    try {
        val geocoder = Geocoder(activity, Locale.getDefault())
        addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)!!
        if (addresses.isNotEmpty()) {
            state = addresses[0].adminArea ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return state
}

fun stringFormat(value: Double): Double {
    return String.format(Locale.US,"%.1f", value).toDouble()
}

fun stringDoubleDigitFormat(value: Double): Double {
    return String.format(Locale.US,"%.2f", value).toDouble()
}

fun resizeMarkerIcon(context:Context,resourceId: Int, width: Int, height: Int): BitmapDescriptor {
    val bitmap = BitmapFactory.decodeResource(context.resources, resourceId)
    val resizedBitmap = Bitmap.createScaledBitmap(bitmap, width, height, false)
    return BitmapDescriptorFactory.fromBitmap(resizedBitmap)
}

fun resizeMarkerIcon1(context:Context,resourceId: Int, width: Int, height: Int): BitmapDescriptor {
    val vectorDrawable = AppCompatResources.getDrawable(context, resourceId)
        ?: return BitmapDescriptorFactory.defaultMarker()
    vectorDrawable.setBounds(0, 0, width, height)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    vectorDrawable.draw(canvas)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

@RequiresApi(Build.VERSION_CODES.O)
fun calculateTimeDifference(inputDateStr: String): Long {
    try {
        val inputDate = Instant.parse(inputDateStr)
        val updatedDate = inputDate.plus(60, ChronoUnit.SECONDS)
        val currentTime = Instant.now()
        Log.d("dsfdsfsd", Duration.between(currentTime, updatedDate).toMillis().toString())
        return Duration.between(currentTime, updatedDate).toMillis()
    } catch (e: Exception) {
        return -1
    }

}

fun convertDate(isoDateTime: String): String {
    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    isoFormat.timeZone = TimeZone.getTimeZone("UTC")
    val date = isoFormat.parse(isoDateTime)
    val calendar = Calendar.getInstance()
    calendar.time = date
    val outputFormat = SimpleDateFormat("MMMM dd, yyyy")
    return outputFormat.format(calendar.time)
}

fun Context.showAlertDialog(
    title: String = "",
    message: String,
    onYesClick: () -> Unit
) {
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton("Yes") { dialog, _ ->
            dialog.dismiss()
            onYesClick()
        }
        .setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        .show()
}

fun isValidPassword(password: String): Boolean {
    val passwordRegex =
        Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\$%^&+=!])(?=\\S+\$).{8,}\$")
    return passwordRegex.matches(password)
}


fun getCompleteAddressFromLatLngAsString(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]

            completeAddress = buildString {
                append(address.thoroughfare ?: "")  // Street name
                append(", ")
                append(address.subThoroughfare ?: "") // Street number
                append(", ")
                append(address.locality ?: "")  // City
                append(", ")
                append(address.adminArea ?: "")  // State
                append(", ")
                append(address.countryName ?: "")  // Country
                append(" ")
                append(address.postalCode ?: "")  // Postal code
            }.trim().replace(", ,", ",")
            if (completeAddress.startsWith(",")) {
                completeAddress = completeAddress.substring(1).trim()
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getSearchLocationString(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]

            Log.d("sdfsfssg",address.postalCode ?: "")
            Log.d("sdfsfssg",address.thoroughfare ?: "")
            Log.d("sdfsfssg",address.subThoroughfare ?: "")
            Log.d("sdfsfssg",address.locality ?: "")
            Log.d("sdfsfssg",address.adminArea ?: "")
            Log.d("sdfsfssg",address.countryName ?: "")
            Log.d("sdfsfssg",address.postalCode ?: "")
            completeAddress = buildString {
                append(address.thoroughfare ?: "")  // Street name
                append(" ")
                append(address.subThoroughfare ?: "") // Street number
                append(" ")
                append(address.locality ?: "")  // City
                append(", ")
                append(address.countryName ?: "")  // Country
                append(" ")
                append(address.postalCode ?: "")  // Postal code
            }.trim().replace(", ,", ",")
            if (completeAddress.startsWith(",")) {
                completeAddress = completeAddress.substring(1).trim()
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getDefaultLocationString(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]

            Log.d("sdfsfssg",address.postalCode ?: "")
            Log.d("sdfsfssg",address.thoroughfare ?: "")
            Log.d("sdfsfssg",address.subThoroughfare ?: "")
            Log.d("sdfsfssg",address.locality ?: "")
            Log.d("sdfsfssg",address.adminArea ?: "")
            Log.d("sdfsfssg",address.countryName ?: "")
            Log.d("sdfsfssg",address.postalCode ?: "")
            completeAddress = buildString {
                append(address.postalCode ?: "")  // Street name
                append(", ")
                append(address.subThoroughfare ?: "") // Street number
                append(", ")
                append(address.locality ?: "")  // City
                append(", ")
                append(address.countryName ?: "")  // Country
            }.trim().replace(", ,", ",")
            if (completeAddress.startsWith(",")) {
                completeAddress = completeAddress.substring(1).trim()
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getStreet(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]
            completeAddress =  address.subLocality ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getState(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]
            completeAddress =  address.adminArea ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getCity(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]
            completeAddress =  address.locality ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getCountry(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]
            completeAddress =  address.countryName ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

fun getPostalCode(
    context: Context,
    latitude: Double,
    longitude: Double
): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    var completeAddress = "Address not found"

    try {
        val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address: Address = addresses[0]
            completeAddress =  address.postalCode ?: ""
        }
    } catch (e: Exception) {
        e.printStackTrace()
        completeAddress = "Unable to fetch address"
    }

    return completeAddress
}

@RequiresApi(Build.VERSION_CODES.O)
fun convertTimestampToTime(timestamp: Long): String {
    val formatter = DateTimeFormatter.ofPattern("hh:mm a")
        .withZone(ZoneId.systemDefault())
    return formatter.format(Instant.ofEpochSecond(timestamp))
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatTimestampTo12Hour(timestamp: String): String {
    val zonedDateTime = ZonedDateTime.parse(timestamp)
    val localTime = zonedDateTime.withZoneSameInstant(ZoneId.systemDefault())
    val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    return localTime.format(formatter)
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatDate(timestamp: String,pattern:String): String {
    val zonedDateTime = ZonedDateTime.parse(timestamp)
    val localTime = zonedDateTime.withZoneSameInstant(ZoneId.systemDefault())
    val formatter = DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)
    return localTime.format(formatter)
}

fun imageToBase64(filePath: String): Pair<String, String>? {
    try {
        val file = File(filePath)
        val extension = file.extension

        val bitmap = BitmapFactory.decodeFile(filePath)

        val outputStream = ByteArrayOutputStream()
        val format = when (extension.lowercase()) {
            "jpg", "jpeg" -> Bitmap.CompressFormat.JPEG
            "png" -> Bitmap.CompressFormat.PNG
            else -> Bitmap.CompressFormat.JPEG // Default format
        }
        bitmap.compress(format, 10, outputStream)

        val compressedBytes = outputStream.toByteArray()
        val base64String = Base64.encodeToString(compressedBytes, Base64.DEFAULT)

        outputStream.close()

        return Pair(base64String, extension)
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return null
}

fun getRandomAlphabetPair(): String {
    val alphabet = ('A'..'Z') // Define a range of uppercase alphabets
    val firstChar = alphabet.random() // Get a random character
    val secondChar = alphabet.random() // Get another random character
    return "$firstChar$secondChar" // Concatenate them into a string
}

fun calculateDaysFromMinutes(minutes: Double): Double {
    val minutesInADay = 1440
    return minutes / minutesInADay
}

fun roundToNextHigherInteger(value: Double): Int {
    return kotlin.math.ceil(value).toInt()
}

fun convertSeconds(seconds: Int): String {
    val day = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60
    return day.toString()
}

fun isLocationNotGermany(context: Context, latitude: Double, longitude: Double): Boolean {
    val geocoder = Geocoder(context, Locale.getDefault())
    return try {
        // Get the address from the latitude and longitude
        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val country = addresses[0].countryName
            country != "Germany"
        } else {
            true // Default to true if no address is found
        }
    } catch (e: Exception) {
        e.printStackTrace()
        true // Default to true in case of an error
    }
}

fun getCurrentDate(): String {
    val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return dateFormat.format(Date())
}


