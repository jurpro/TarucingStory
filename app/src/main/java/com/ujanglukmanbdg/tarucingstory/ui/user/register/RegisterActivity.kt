package com.ujanglukmanbdg.tarucingstory.ui.user.register

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityRegisterBinding
import com.ujanglukmanbdg.tarucingstory.ui.user.login.LoginActivity

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var registerViewModel: RegisterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        supportActionBar?.hide()

        registerViewModel = ViewModelProvider(this)[RegisterViewModel::class.java]

        setupAction()
        playActivity()
        setButtonClick()
        validateRegister()

    }

    private fun setButtonClick(){
        binding.registerLogIn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun setupAction() {
        binding.registerButton.setOnClickListener {
            val name = binding.registerNameEditText.text.toString()
            val email = binding.registerEmailEditText.text.toString()
            val password = binding.registerPasswordEditText.text.toString()

            registerViewModel.register(name,email,password)

        }
    }

    private fun validateRegister() {
        val owner = this
        registerViewModel.apply {
            isLoading.observe(owner) {
                isLoading(it)
                isLoadingIntent(it)
            }
            apiResponse.observe(owner) { message ->
                Toast.makeText(owner, message, Toast.LENGTH_SHORT).show()
            }
            isNameEmpty.observe(owner) {
                if (it) {
                    binding.registerNameEditText.error = resources.getString(R.string.requires_name)
                }
            }
            isEmailEmpty.observe(owner) {
                if (it) {
                    binding.registerEmailEditText.error = resources.getString(R.string.requires_email)
                }
            }
            isPasswordEmpty.observe(owner) {
                if (it) {
                    binding.registerPasswordEditText.error = resources.getString(R.string.requires_password)
                }
            }
            isPasswordValid.observe(owner) {
                binding.registerPasswordEditText.error = if (it) resources.getString(R.string.password_invalid) else null
            }
        }
    }

    private fun playActivity() {
        ObjectAnimator.ofFloat(binding.registerIvSlide, View.TRANSLATION_X, -30f, 30f).apply {
            duration = 4000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }.start()

        val titleRegister = ObjectAnimator.ofFloat(binding.registerHeaderTv, View.ALPHA,0f, 1f).setDuration(500)
        val nameRegister = ObjectAnimator.ofFloat(binding.registerNameTitle, View.ALPHA,0f, 1f).setDuration(500)
        val nameRegisterEditText = ObjectAnimator.ofFloat(binding.registerNameEditText, View.ALPHA,0f, 1f).setDuration(500)
        val emailRegister = ObjectAnimator.ofFloat(binding.registerEmailTv, View.ALPHA,0f, 1f).setDuration(500)
        val emailRegisterEditText = ObjectAnimator.ofFloat(binding.registerEmailEditText, View.ALPHA,0f, 1f).setDuration(500)
        val passwordRegister = ObjectAnimator.ofFloat(binding.registerPasswordTv, View.ALPHA,0f, 1f).setDuration(500)
        val passwordRegisterEditText = ObjectAnimator.ofFloat(binding.registerPasswordEditText, View.ALPHA,0f, 1f).setDuration(500)
        val buttonRegister = ObjectAnimator.ofFloat(binding.registerButton, View.ALPHA,0f, 1f).setDuration(500)

        AnimatorSet().apply {
            playSequentially(
                titleRegister,
                nameRegister,
                nameRegisterEditText,
                emailRegister,
                emailRegisterEditText,
                passwordRegister,
                passwordRegisterEditText,
                buttonRegister)
            start()
        }
    }

    private fun isLoading(value:Boolean){
        if (value){
            binding.apply {
                registerButton.isEnabled = false
                progressBarRegister.visibility = View.VISIBLE
            }
        }else{
            binding.apply {
                registerButton.isEnabled = true
                progressBarRegister.visibility = View.GONE
            }
        }
    }

    private fun isLoadingIntent(value: Boolean){
        if (value) return
        startActivity(Intent(this, LoginActivity::class.java))
    }
}