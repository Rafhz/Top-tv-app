package com.toptv.tv.data

data class Channel(
    val id: String,
    val number: Int,
    val name: String,
    val category: String,
    val accent: Long,
    val program: String,
    val schedule: String,
)
