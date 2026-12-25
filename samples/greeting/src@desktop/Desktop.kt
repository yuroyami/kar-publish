package com.example.kar

import answer.ANSWER_CONSTANT
import answer.compute_answer
import kotlinx.cinterop.ExperimentalForeignApi

/** Shared by linuxX64 and mingwX64, and calls C code through the commonized interop. */
@OptIn(ExperimentalForeignApi::class)
fun desktopAnswer(): Int = compute_answer(ANSWER_CONSTANT)
