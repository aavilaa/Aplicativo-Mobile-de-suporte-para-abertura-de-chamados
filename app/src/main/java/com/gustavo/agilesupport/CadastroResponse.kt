
package com.gustavo.agilesupport

data class CadastroResponse(

    val success: Boolean,
    val message: String,

    val accessToken: String? = null
)