package com.par9uet.jm.retrofit.model

data class SignInHistoryFilterResponse(
    val status: String? = null,
    val code: String? = null,
    val msg: String? = null,
    val error: String? = null,
    val errorMsg: String? = null,
    val list: List<Item>? = null,
) {
    data class Item(
        val id: String? = null,
        val year: String? = null,
        val month: String? = null,
        val img: String? = null,
    )
}
