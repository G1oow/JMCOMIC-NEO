package com.par9uet.jm.retrofit.model

data class SignInHistoryOptionsResponse(
    val status: String? = null,
    val code: String? = null,
    val msg: String? = null,
    val error: String? = null,
    val errorMsg: String? = null,
    val list: List<Option>? = null,
) {
    data class Option(
        val title: String? = null,
    )
}
