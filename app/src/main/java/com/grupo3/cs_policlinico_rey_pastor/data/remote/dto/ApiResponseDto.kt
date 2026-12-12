package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean?,
    val data: T?,
    val code: String?,
    val message: String?
)
