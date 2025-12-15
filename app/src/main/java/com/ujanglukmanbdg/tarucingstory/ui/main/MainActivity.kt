package com.ujanglukmanbdg.tarucingstory.ui.main

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityMainBinding
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity
import com.ujanglukmanbdg.tarucingstory.ui.user.login.LoginActivity
import com.ujanglukmanbdg.tarucingstory.ui.user.register.RegisterActivity
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var mainViewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        validateUser()
        setupView()
        setupAction()
        playAnimation()
    }

    private fun validateUser(){
        mainViewModel = ViewModelProvider(this, ViewModelFactory(UserPreference.getInstance(dataStore), this))[MainViewModel::class.java]

        mainViewModel.getUser().observe(this) { user ->
            if (user.isLogin) {
                    Intent(this@MainActivity, ListStoriesActivity::class.java).let {
                        it.putExtra(ListStoriesActivity.EXTRA_TOKEN, user.token)
                        startActivity(it)
                        finish()
                    }
            }
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun setupView() {
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.hide(WindowInsets.Type.statusBars())
        } else {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
        }
        supportActionBar?.hide()
    }

    private fun setupAction() {
        binding.buttonWelcomeLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        binding.buttonWelcomeRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun playAnimation() {
        ObjectAnimator.ofFloat(binding.welcomeSlide, View.TRANSLATION_X, -30f, 30f).apply {
            duration = 4000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }.start()

        val login = ObjectAnimator.ofFloat(binding.buttonWelcomeLogin, View.ALPHA, 1f).setDuration(500)
        val register = ObjectAnimator.ofFloat(binding.buttonWelcomeRegister, View.ALPHA, 1f).setDuration(500)
        val title = ObjectAnimator.ofFloat(binding.welcomeTitle, View.ALPHA, 1f).setDuration(500)
        val description = ObjectAnimator.ofFloat(binding.welcomeDescription, View.ALPHA, 1f).setDuration(500)

        val together = AnimatorSet().apply {
            playTogether(login, register)
        }

        AnimatorSet().apply {
            playSequentially(title, description, together)
            start()
        }
    }
}