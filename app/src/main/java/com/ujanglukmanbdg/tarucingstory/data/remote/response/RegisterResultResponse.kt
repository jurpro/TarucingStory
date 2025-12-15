package com.ujanglukmanbdg.tarucingstory.data.remote.response

import com.google.gson.annotations.SerializedName

data class RegisterResultResponse(

	@field:SerializedName("error")
	val error: Boolean,

	@field:SerializedName("message")
	val message: String
)
