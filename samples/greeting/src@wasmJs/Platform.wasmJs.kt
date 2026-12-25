package com.example.kar

actual fun platformName(): String = "Wasm (" + webOnly() + ")"
