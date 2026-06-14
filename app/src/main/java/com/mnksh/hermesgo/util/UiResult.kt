package com.mnksh.hermesgo.util

sealed interface UiResult<out T> {
    data class Success<T>(val data: T) : UiResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : UiResult<Nothing>

    val isSuccess: Boolean get() = this is Success

    fun <R> map(transform: (T) -> R): UiResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
    }

    fun getOrNull(): T? = (this as? Success)?.data

    companion object {
        fun <T> success(data: T): UiResult<T> = Success(data)
        fun error(message: String, cause: Throwable? = null): UiResult<Nothing> = Error(message, cause)
    }
}

inline fun <T> UiResult<T>.onSuccess(action: (T) -> Unit): UiResult<T> {
    if (this is UiResult.Success) action(data)
    return this
}

inline fun <T> UiResult<T>.onFailure(action: (message: String) -> Unit): UiResult<T> {
    if (this is UiResult.Error) action(message)
    return this
}
