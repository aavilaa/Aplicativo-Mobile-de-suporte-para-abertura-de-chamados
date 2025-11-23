package com.gustavo.agilesupport

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {


    @POST("/api/login") // Ajuste o endpoint conforme a sua API
    fun loginUser(@Body request: CadastroRequest): Call<CadastroResponse>

}