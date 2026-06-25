package ru.newfintecth.fintech.telegram.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties


@JsonIgnoreProperties(ignoreUnknown = true)
data class DebtRs (
    val snils: String? = null,
    val category: String? = null,
    val region: String? = null,
    val address: String? = null,
    val fio: String? = null,
    val inn: String? = null,
    val extrajudicialBankruptcy: String? = null,
    val legalCase: LegalCaseDto? = null,
    val message: String? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class LegalCaseDto (
    val number: String? = null,
    val managerFio: String? = null,
    val description: String? = null,
    val date: String? = null,
)
