package com.daliely.touristguide.util

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object NetworkErrorHandler {
    fun messageFor(throwable: Throwable): String {
        return when (throwable) {
            is UnknownHostException -> "No internet connection."
            is SocketTimeoutException -> "The request timed out. Please try again."
            is IOException -> "Network error. Please check your connection."
            is HttpException -> messageForCode(throwable.code())
            else -> "Something went wrong. Please try again."
        }
    }

    fun codeFor(throwable: Throwable): Int? = (throwable as? HttpException)?.code()

    private fun messageForCode(code: Int): String = when (code) {
        400 -> "Invalid request."
        401, 403 -> "Access denied. Check the Geoapify API key configuration."
        404 -> "No results found."
        429 -> "Too many requests. Please wait a moment and try again."
        in 500..599 -> "Service is temporarily unavailable. Please try again later."
        else -> "Request failed ($code)."
    }

    fun isRetryable(throwable: Throwable): Boolean {
        return when (throwable) {
            is SocketTimeoutException -> true
            is IOException -> throwable !is UnknownHostException
            is HttpException -> throwable.code() == 429 || throwable.code() in 500..599
            else -> false
        }
    }
}
