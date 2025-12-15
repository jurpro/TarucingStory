package com.ujanglukmanbdg.tarucingstory.ui.user.login

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityLoginBinding
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity
import com.ujanglukmanbdg.tarucingstory.ui.user.register.RegisterActivity
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore

class LoginActivity : AppCompatActivity() {
    private lateinit var loginViewModel: LoginViewModel
    private lateinit var binding: ActivityLoginBinding
    private lateinit var user: UserModelStory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        supportActionBar?.hide()

        setupAction()
        setupViewModel()
        validateLogin()
        playActivity()
    }

    private fun validateLogin(){
        val loginOwner = this
        loginViewModel.apply {
            isLoading.observe(loginOwner) {
                isLoading(it)
            }
            apiResponse.observe(loginOwner) { message ->
                Toast.makeText(loginOwner, message, Toast.LENGTH_SHORT).show()
            }
            isEmailEmpty.observe(loginOwner) {
                if (it) {
                    binding.loginEmailEditText.error = resources.getString(R.string.requires_email)
                }
            }
            isPasswordEmpty.observe(loginOwner) {
                if (it) {
                    binding.loginPasswordEditText.error = resources.getString(R.string.requires_password)
                }
            }
            isPasswordValid.observe(loginOwner) {
                binding.loginPasswordEditText.error = if (it) resources.getString(R.string.password_invalid) else null
            }
        }
    }

    private fun playActivity() {
        ObjectAnimator.ofFloat(binding.loginIvSlide, View.TRANSLATION_X, -30f, 30f).apply {
            duration = 4000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }.start()

        val titleLogin = ObjectAnimator.ofFloat(binding.loginTvTitle, View.ALPHA,0f, 1f).setDuration(500)
        val messageLogin = ObjectAnimator.ofFloat(binding.loginTvMessage, View.ALPHA,0f, 1f).setDuration(500)
        val emailLogin = ObjectAnimator.ofFloat(binding.loginTvEmail, View.ALPHA,0f, 1f).setDuration(500)
        val emailLoginEditText = ObjectAnimator.ofFloat(binding.loginEmailEditText, View.ALPHA,0f, 1f).setDuration(500)
        val passwordLogin = ObjectAnimator.ofFloat(binding.loginTvPassword, View.ALPHA,0f, 1f).setDuration(500)
        val passwordLoginEditText = ObjectAnimator.ofFloat(binding.loginPasswordEditText, View.ALPHA,0f, 1f).setDuration(500)
        val buttonLogin = ObjectAnimator.ofFloat(binding.loginButton, View.ALPHA,0f, 1f).setDuration(500)

        binding.loginRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        AnimatorSet().apply {
            playSequentially(
                titleLogin,
                messageLogin,
                emailLogin,
                emailLoginEditText,
                passwordLogin,
                passwordLoginEditText,
                buttonLogin)
            start()
        }
    }

    private fun setupViewModel(){
        loginViewModel = ViewModelProvider(this, ViewModelFactory(UserPreference.getInstance(dataStore), this))[LoginViewModel::class.java]

        loginViewModel.getUser().observe(this) { user ->
            Log.d(resources.getString(R.string.login_success), user.token)
            this.user = user

            Log.d(resources.getString(R.string.login_activity), "Token: ${user.token}")
            if (this.user.isLogin) {
                Intent(this@LoginActivity, ListStoriesActivity::class.java).let {
                    it.putExtra(ListStoriesActivity.EXTRA_TOKEN, user.token)
                    startActivity(it)
                    finish()
                }
                Toast.makeText(this, resources.getString(R.string.login_success_story), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupAction() {
        binding.loginButton.setOnClickListener {
            val email = binding.loginEmailEditText.text.toString()
            val password = binding.loginPasswordEditText.text.toString()

            loginViewModel.loginUser(email,password)
        }
    }

    private fun isLoading(value:Boolean){
        if (value){
            binding.apply {
                progressbarLogin.visibility = View.VISIBLE
                loginButton.isEnabled = false
            }
        }else{
            binding.apply {
                progressbarLogin.visibility = View.GONE
                loginButton.isEnabled = true
            }
        }
    }
}