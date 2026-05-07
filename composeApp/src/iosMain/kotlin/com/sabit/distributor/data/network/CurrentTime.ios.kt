package com.sabit.distributor.data.network

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

actual fun nowAsOrderDateString(): String {
    val df = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd HH:mm:ss"
        locale = NSLocale("en_US_POSIX")
    }
    return df.stringFromDate(NSDate())
}