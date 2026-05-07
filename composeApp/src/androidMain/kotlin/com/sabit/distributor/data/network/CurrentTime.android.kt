package com.sabit.distributor.data.network

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun nowAsOrderDateString(): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())