package com.ujanglukmanbdg.tarucingstory.ui.user.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.data.remote.response.LoginResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.retrofit.ApiConfig
import com.ujanglukmanbdg.tarucingstory.utils.customtext.MyPasswordText
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginViewModel(private val pref: UserPreference) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _apiResponse = MutableLiveData<String>()
    val apiResponse: LiveData<String> = _apiResponse

    private val _isEmailEmpty = MutableLiveData<Boolean>()
    val isEmailEmpty: LiveData<Boolean> = _isEmailEmpty

    private val _isPasswordEmpty = MutableLiveData<Boolean>()
    val isPasswordEmpty: LiveData<Boolean> = _isPasswordEmpty

    private val _isEmailValid = MutableLiveData<Boolean>()

    private val _isPasswordValid = MutableLiveData<Boolean>()
    val isPasswordValid: LiveData<Boolean> = _isPasswordValid

    fun getUser(): LiveData<UserModelStory> {
        return pref.getUser().asLiveData()
    }

    fun login(user:UserModelStory) {
        viewModelScope.launch {
            pref.login(user)
        }
    }

    private fun emailValidation(email: String) : Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun passwordValidation(password: String) : Boolean {
        return password.length >= MyPasswordText.MINIMUM_PASSWORD
    }

    private fun formNotEmpty(email: String, password: String): Boolean {
        var isNotEmpty = true

        if (email.isEmpty()) {
            _isEmailEmpty.value = true
            isNotEmpty = false
        }
        if (password.isEmpty()) {
            _isPasswordEmpty.value = true
            isNotEmpty = false
        }
        return isNotEmpty
    }

    private fun formValidation(email: String,password: String): Boolean {
        var isValid = true

        if (formNotEmpty(email,password)) {
            if (!emailValidation(email)) {
                _isEmailValid.value = false
                isValid = false
            } else if (!passwordValidation(password)) {
                _isPasswordValid.value = false
                isValid = false
            }
        } else { isValid = false}
        return isValid
    }

    fun loginUser(email: String, password: String) {
        if (formValidation(email,password)) {
            val client = ApiConfig.getApiService().postLogin(email, password)

            _isLoading.value = true
            client.enqueue(object : Callback<LoginResultResponse> {
                override fun onResponse(
                    call: Call<LoginResultResponse>,
                    response: Response<LoginResultResponse>
                ){
                    val responseBody = response.body()
                    if (response.isSuccessful && responseBody != null) {
                        val error = responseBody.error

                        if (!error) {
                            val user = UserModelStory(
                                responseBody.loginResult.userId,
                                responseBody.loginResult.name,
                                responseBody.loginResult.token,
                                true,
                            )
                            login(user)
                            _isLoading.value = false
                            _apiResponse.value = responseBody.message
                        } else {
                            _isLoading.value = false
                            _apiResponse.value = LOGIN_FAILED
                        }
                    } else {
                        _isLoading.value = false
                        _apiResponse.value = WRONG_CREDENTIALS
                    }
                }

                override fun onFailure(call: Call<LoginResultResponse>, t: Throwable) {
                    _isLoading.value = false
                    _apiResponse.value = t.message
                }

            })
        }
    }

    companion object {
        const val LOGIN_FAILED = "Login failed"
        const val WRONG_CREDENTIALS = "Wrong Credentials"
    }
}
