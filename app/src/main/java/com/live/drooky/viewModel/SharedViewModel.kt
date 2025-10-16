package com.live.drooky.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.live.drooky.model.SignupResponse

class SharedViewModel: ViewModel() {
    private val _walkThrough = MutableLiveData<Int>()
    private val _profile = MutableLiveData<SignupResponse.Body?>()

    val walkThrough: LiveData<Int> get() = _walkThrough
    val profile: LiveData<SignupResponse.Body?> get() = _profile

    fun getWalkthrough(type:Int) {
        _walkThrough.value = type
    }
    fun setProfileData(data:SignupResponse.Body?) {
        _profile.value = data
    }


}