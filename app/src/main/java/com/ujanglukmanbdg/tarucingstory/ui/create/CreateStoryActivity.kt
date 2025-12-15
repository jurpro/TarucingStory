package com.ujanglukmanbdg.tarucingstory.ui.create

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.FusedLocationProviderClient
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.remote.response.AddNewStoryResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.retrofit.ApiConfig
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityCreateStoryBinding
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity
import com.ujanglukmanbdg.tarucingstory.ui.user.login.LoginActivity
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.Utils
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import kotlin.toString

class CreateStoryActivity : AppCompatActivity() {
    private lateinit var binding : ActivityCreateStoryBinding
    private lateinit var token :String
    private var getFileImage: File? = null
    private lateinit var createStoryViewModel: CreateStoryViewModel

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLocation: Location? = null

    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->

            val allPermissionGranted = permissions.entries.all { it.value }

            if (allPermissionGranted) {
                getMyLastLocation()
                Toast.makeText(this, getString(R.string.all_permission_granted), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.partial_permission_granted), Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCreateStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        supportActionBar?.apply { setDisplayHomeAsUpEnabled(true) }
        setCreateStory()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

    }

    private fun requestCameraAndLocationPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            !permissionsToRequest.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionsLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            Toast.makeText(this, getString(R.string.all_permission_granted), Toast.LENGTH_SHORT).show()
        }
    }

    private fun setCreateStory(){
        token = intent.getStringExtra(EXTRA_TOKEN).toString()

        val mBundle = Bundle()
        mBundle.putString(EXTRA_TOKEN, token)

        createStoryViewModel = ViewModelProvider(this, ViewModelFactory(UserPreference.getInstance(dataStore), this))[CreateStoryViewModel::class.java]

        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }
        createStoryViewModel.getUser().observe(this) { user ->
            if (user.isLogin) {
                supportActionBar?.title = user.name
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
        binding.apply {
            addButtonCamera.setOnClickListener { startCameraX() }
            addButtonGallery.setOnClickListener { startGallery() }
            addButtonUpload.setOnClickListener { uploadImage() }
        }
    }

    private fun uploadImage() {
        if (getFileImage != null) {
            val file = Utils().reduceFileImage(getFileImage as File)
            val description = binding.addInputTextDescription.text.toString().toRequestBody("text/plain".toMediaType())
            val requestImageFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val imageMultipart: MultipartBody.Part = MultipartBody.Part.createFormData("photo", file.name, requestImageFile)
            val latStory = currentLocation?.latitude?.toFloat()
            val lonStory = currentLocation?.longitude?.toFloat()

            val service = ApiConfig.getApiService().postStory(
                "Bearer $token",
                description,
                imageMultipart,
                latStory,
                lonStory
            )

            val ownerCreateStory = this

            service.enqueue(object : Callback<AddNewStoryResultResponse> {
                override fun onResponse(
                    call: Call<AddNewStoryResultResponse>,
                    response: Response<AddNewStoryResultResponse>
                ) {
                    if (response.isSuccessful) {
                        val responseBody = response.body()
                        if ((responseBody != null) && !responseBody.error) {
                            Toast.makeText(ownerCreateStory, responseBody.message, Toast.LENGTH_SHORT).show()
                            startActivity(Intent(ownerCreateStory, ListStoriesActivity::class.java))
                        }
                    } else {
                        Toast.makeText(ownerCreateStory, response.message(), Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<AddNewStoryResultResponse>, t: Throwable) {
                    Toast.makeText(ownerCreateStory, resources.getString(R.string.retrofit_instance_failed), Toast.LENGTH_SHORT).show()
                }
            })
        } else {
            Toast.makeText(this, resources.getString(R.string.retrofit_failed_image), Toast.LENGTH_SHORT).show()
        }
    }

    private fun startGallery() {
        val intent = Intent()
        intent.action = Intent.ACTION_GET_CONTENT
        intent.type = "image/*"
        val chooser = Intent.createChooser(intent, resources.getString(R.string.choose_picture))
        launcherIntentGallery.launch(chooser)
    }

    private fun startCameraX() {
        val intent = Intent(this, CameraShootActivity::class.java)
        launcherIntentCameraX.launch(intent)
    }

    private val launcherIntentCameraX = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == CAMERA_X_RESULT) {
            val myFile = it.data?.getSerializableExtra(resources.getString(R.string.file_picture)) as File
            val isBackCamera = it.data?.getBooleanExtra(resources.getString(R.string.camera_back), true) as Boolean

            getFileImage = myFile
            val result = Utils().rotateBitmap(
                BitmapFactory.decodeFile(getFileImage?.path),
                isBackCamera
            )

            binding.addPreviewImage.setImageBitmap(result)
        }
    }

    private val launcherIntentGallery = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val selectedImg: Uri = result.data?.data as Uri
            val myFile = Utils().uriToFile(selectedImg, this)
            getFileImage = myFile
            binding.addPreviewImage.setImageURI(selectedImg)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        requestCameraAndLocationPermissions()
    }

    private fun checkPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun getMyLastLocation() {
        if(checkPermission(Manifest.permission.ACCESS_FINE_LOCATION) &&
            checkPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
        ){
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    currentLocation = location
                } else {
                    Toast.makeText(this, getString(R.string.maps_location_error), Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            requestPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        finish()
        return super.onSupportNavigateUp()
    }

    companion object{
        const val EXTRA_TOKEN = "extra_token"
        const val CAMERA_X_RESULT = 200
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
        private const val REQUEST_CODE_PERMISSIONS = 10
      //  const val PERMISSION_GRANTED = stringResource(getString(R.string.all_permission_granted))
    }
}