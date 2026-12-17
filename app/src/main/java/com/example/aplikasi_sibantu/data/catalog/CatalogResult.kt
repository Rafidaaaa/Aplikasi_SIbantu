package com.example.aplikasi_sibantu.data.catalog

sealed class CatalogResult<out T> {
    data class Success<T>(val data: T) : CatalogResult<T>()
    data class Error(val message: String) : CatalogResult<Nothing>()
}
