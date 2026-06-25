package ru.newfintecth.fintech.telegram.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

data class ClientRequest(
    val age: Int = 32,
    val income: Long,
    val monthlyDebt: Long,
    val creditHistoryLengthMonths: Int = 0,
    val currentLoans: Int = 0,
    val delinquencies: Int = 0,
    val employmentMonths: Int = 24,
    val employmentType: String = "OFFICIAL"
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class ScoreResponse(
    val score: Int,
    val decision: Decision,
    val maxLimit: Double
)

enum class Decision {
    APPROVE,
    APPROVE_WITH_LIMIT,
    MANUAL_REVIEW,
    DECLINE
}
