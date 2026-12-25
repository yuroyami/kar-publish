package com.example.kar

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Greets [name] from the current platform. */
fun greet(name: String): String = "Hello, $name, from ${platformName()}!"

fun greetings(vararg names: String): Flow<String> = flowOf(*names.map { greet(it) }.toTypedArray())

expect fun platformName(): String
