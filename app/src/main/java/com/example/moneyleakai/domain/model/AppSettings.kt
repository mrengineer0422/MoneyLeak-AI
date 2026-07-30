package com.example.moneyleakai.domain.model

data class AppSettings(
    val name: String = "",
    val email: String = "",
    val authProvider: String = "",
    val profilePhotoUri: String = "",
    val city: String = "",
    val monthlyIncomePaise: Long = 0,
    val salaryCreditDay: Int = 1,
    val currencyCode: String = "INR",
    val budgetAlertsEnabled: Boolean = true,
    val isLoggedIn: Boolean = false
)
