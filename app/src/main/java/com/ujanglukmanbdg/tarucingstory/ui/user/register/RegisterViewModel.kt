package com.ujanglukmanbdg.tarucingstory.ui.user.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ujanglukmanbdg.tarucingstory.data.remote.response.RegisterResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.retrofit.ApiConfig
import com.ujanglukmanbdg.tarucingstory.utils.customtext.MyPasswordText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterViewModel(): ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading : LiveData<Boolean> = _isLoading

    private val _isNameEmpty = MutableLiveData<Boolean>()
    val isNameEmpty : LiveData<Boolean> = _isNameEmpty

    private val _isEmailValid = MutableLiveData<Boolean>()

    private val _isEmailEmpty = MutableLiveData<Boolean>()
    val isEmailEmpty : LiveData<Boolean> = _isEmailEmpty

    private val _isPasswordEmpty = MutableLiveData<Boolean>()
    val isPasswordEmpty : LiveData<Boolean> = _isPasswordEmpty

    private val _isPasswordValid = MutableLiveData<Boolean>()
    val isPasswordValid : LiveData<Boolean> = _isPasswordValid

    private val _apiResponse = MutableLiveData<String>()
    val apiResponse : LiveData<String> = _apiResponse

    private fun passwordValidation(password: String): Boolean {
        return password.length >= MyPasswordText.MINIMUM_PASSWORD
    }

    private fun emailValidation(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun formNotEmpty(name: String, email:String, password:String): Boolean {
        var isNotEmpty = true

        when {
            name.isEmpty() -> {
                _isNameEmpty.value = true
                isNotEmpty = false
            }
            password.isEmpty() -> {
                _isPasswordEmpty.value = true
                isNotEmpty = false
            }
            email.isEmpty() -> {
                _isEmailEmpty.value = true
                isNotEmpty = false
            }
        }
        return isNotEmpty
    }

    private fun formValidation(
        name: String,
        email: String,
        password: String
    ): Boolean {
        var isValid = true

        if (formNotEmpty(name,email, password)) {
            if (!emailValidation(email)) {
                _isEmailValid.value = false
                isValid = false
            } else if (!passwordValidation(password)) {
                _isPasswordValid.value = false
                isValid = false
            }
        } else {
            isValid = false
        }
        return isValid
    }

    fun register(
        name: String,
        email: String,
        password: String
    ) {
        if (formValidation(name, email, password)) {
            val client = ApiConfig.getApiService().postRegister(name, email, password)
            _isLoading.value = true
            client.enqueue(object : Callback<RegisterResultResponse> {
                override fun onResponse(
                    call: Call<RegisterResultResponse>,
                    response: Response<RegisterResultResponse>
                ){
                    val responseBody = response.body()
                    if (response.isSuccessful && responseBody != null) {
                        val error = responseBody.error

                        if (!error) {
                            _isLoading.value = false
                            _apiResponse.value = responseBody.message
                        } else {
                            _isLoading.value = true
                            _apiResponse.value = REGISTER_FAILED
                        }
                    } else {
                        _isLoading.value = false
                        _apiResponse.value = REGISTER_SUCCESSFUL
                    }
                }

                override fun onFailure(call: Call<RegisterResultResponse>, t: Throwable) {
                    _isLoading.value = true
                    _apiResponse.value = t.message
                }
            })
        }
    }

    companion object {
        const val REGISTER_SUCCESSFUL = "Successfully created user"
        const val REGISTER_FAILED = "Failed to create user"
    }
}