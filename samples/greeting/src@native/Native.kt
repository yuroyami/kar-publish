package com.example.kar

import okio.ByteString.Companion.encodeUtf8

/** Shared by every native platform, and uses a native-only dependency. */
fun nativeHash(text: String): String = text.encodeUtf8().sha256().hex()
