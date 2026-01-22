package com.nhoeller.manypixels.core.data.util

object IdGenerator {
    private var id = 0
    fun getNextId(): Int {
        return id++
    }
}