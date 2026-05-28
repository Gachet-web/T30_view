package com.example.t30_view.ui.ftp

data class FtpItem(
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val timestamp: String
)
