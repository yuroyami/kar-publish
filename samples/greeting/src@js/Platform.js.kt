package com.example.kar

actual fun platformName(): String = "JS (" + webOnly() + ")"
