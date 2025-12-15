package com.ujanglukmanbdg.tarucingstory.ui.user.profile

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityUserProfileBinding
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesViewModel
import com.ujanglukmanbdg.tarucingstory.ui.main.MainActivity
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore

class UserProfileActivity : AppCompatActivity() {
    private lateinit var bindiing: ActivityUserProfileBinding

    private lateinit var userProfileViewModel: ListStoriesViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bindiing = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(bindiing.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.user_profile_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        getUserOnline()
        setUtilitySettings()
        setLogoutButton()
    }

    private fun getUserOnline(){
        userProfileViewModel = ViewModelProvider(this,
            ViewModelFactory(UserPreference.getInstance(dataStore), this)
        )[ListStoriesViewModel::class.java]

        userProfileViewModel.getUser().observe(this) { user ->
            if (user.isLogin) {
                supportActionBar?.apply {
                    title = "${user.name}'s Profile"
                    setDisplayHomeAsUpEnabled(true)
                }
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    private fun setUtilitySettings() {
        val memberPhoto = R.drawable.lukman_borobudur_sore
        bindiing.profileMemberSettings.apply {
            Glide.with(this@UserProfileActivity)
                .load(memberPhoto)
                .circleCrop()
                .into(imgItemSettingHeaderPhotoMember)
            tvItemSettingHeaderUsername.text = getString(R.string.home_greetings_name)
            tvItemImgItemSettingHeaderFullName.apply {
                text = getString(R.string.settings_menu_greetings_story)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            }
            tvItemTvItemSettingHeaderStatus.apply {
                text = getString(R.string.settings_menu_greetings_status)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            }
        }
    }

    private fun setLogoutButton(){
        bindiing.includeSettingLogout.apply {
            cardSettingsLogout.setOnClickListener {
                Toast.makeText(this@UserProfileActivity, getString(R.string.logout_success), Toast.LENGTH_SHORT).show()

                userProfileViewModel.logout()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        finish()
        return super.onSupportNavigateUp()
    }
}