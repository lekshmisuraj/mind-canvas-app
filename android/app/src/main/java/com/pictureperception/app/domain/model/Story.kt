package com.pictureperception.app.domain.model

data class Story(
    val id: String,
    val pictureId: String,
    val text: String,
    val audioFilePath: String?,
    val duration: Long?, // in milliseconds
    val createdAt: Long
)