package com.example.usbtether

interface Shell {
    fun run(vararg cmd: String): Shell.Result
    data class Result(val code: Int, val out: String, val err: String) {
        val ok get() = code == 0
    }
}