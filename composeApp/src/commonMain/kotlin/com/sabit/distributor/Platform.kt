package com.sabit.distributor

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform