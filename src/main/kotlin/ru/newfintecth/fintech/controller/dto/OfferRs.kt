package ru.newfintecth.fintech.controller.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import java.math.BigDecimal
import kotlin.Long

data class OfferRs (
    val offers: List<OfferDto>
)

data class OfferDto (
    val id: Long,
    val cpaExid: Long,
    val logo: String,
    val type: String,
    val name: String,
    val displayName: String,
    val newAgeFrom: Int,
    val newAgeTo: Int,
    val newSumFrom: Long,
    val newSumTo: Long,
    val newTermFrom: Int,
    val newTermTo: Int,
    val newPercentFrom: BigDecimal,
    val newPercentTo: BigDecimal,
    val trackingLink: String?,
    val approvePercentTo: BigDecimal?,
    var approveLevel: String?,
    @JsonIgnore
    val slug: String,
    @JsonIgnore
    val approveBlocks: Int,
    val banner: String?,
    var extra: Boolean,
)
