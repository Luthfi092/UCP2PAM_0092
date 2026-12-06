package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val ARG_ID = "id"
    const val DETAIL = "detail/{$ARG_ID}"
    const val FORM = "form?$ARG_ID={$ARG_ID}"

    fun detail(id: Int) = "detail/$id"

    /** id = null -> Tambah, id = angka -> Edit */
    fun form(id: Int? = null) = if (id == null) "form" else "form?$ARG_ID=$id"
}
