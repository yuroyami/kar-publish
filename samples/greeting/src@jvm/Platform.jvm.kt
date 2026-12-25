package com.example.kar

actual fun platformName(): String = "JVM " + System.getProperty("java.specification.version")
