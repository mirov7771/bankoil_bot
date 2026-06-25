package ru.newfintecth.fintech.database.model

import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import ru.nemodev.platform.core.db.entity.AbstractEntity
import ru.nemodev.platform.core.extensions.isNotNullOrEmpty
import ru.newfintecth.fintech.controller.dto.OfferDto
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID
import kotlin.String

@Table("offer_entity")
class OfferEntity (
    id: UUID,
    createdAt: LocalDateTime,
    updatedAt: LocalDateTime,
    @Column("type")
    val type: String,
    @Column("company_name")
    val companyName: String,
    @Column("slug")
    val slug: String,
    @Column("name")
    val name: String?,
    @Column("banner")
    val banner: String?,
    @Column("year_from")
    val yearFrom: Int?,
    @Column("year_to")
    val yearTo: Int?,
    @Column("term_from")
    val termFrom: Int?,
    @Column("term_to")
    val termTo: Int?,
    @Column("amount_from")
    val amountFrom: Long?,
    @Column("amount_to")
    val amountTo: Long?,
    @Column("psk_from")
    val pskFrom: BigDecimal?,
    @Column("psk_to")
    val pskTo: BigDecimal?,
    @Column("rate_from")
    val rateFrom: BigDecimal?,
    @Column("rate_to")
    val rateTo: BigDecimal?,
    @Column("term_no_percent")
    val termNoPercent: Int?,
    @Column("geo")
    val geo: String?,
    @Column("approve")
    var approve: String?,
    @Column("epc")
    var epc: BigDecimal?,
    @Column("payout")
    val payout: BigDecimal?,
    @Column("acr_cr")
    var acrCr: BigDecimal?,
    @Column("ar_tr")
    var arTr: BigDecimal?,
    @Column("tracking_link")
    val trackingLink: String,
    @Column("logo")
    val logo: String,
    @Column("offer_id")
    val offerId: Long?,
    @Column("lead_su_url")
    val leadSuUrl: String?,
    @Column("lead_gid_url")
    val leadGidUrl: String?,
    @Column("multy_web_url")
    val multyWebUrl: String?,
    @Column("url_strategy")
    val urlStrategy: String?,
): AbstractEntity<UUID>(id) {
    fun toDto(
        sub4: String,
        sub5: String,
        strategy: String,
    ): OfferDto {
        val offerId = this.offerId ?: this.trackingLink.split("offer_id=")[1].split("&")[0].toLong()
        return OfferDto(
            type = this.type,
            displayName = this.companyName,
            slug = this.slug,
            name = this.companyName,
            banner = this.banner,
            newAgeFrom = this.yearFrom ?: 18,
            newAgeTo = this.yearTo ?: 100,
            newTermFrom = this.termFrom ?: 0,
            newTermTo = this.termTo ?: 31,
            newSumFrom = this.amountFrom ?: 0,
            newSumTo = this.amountTo ?: 30000,
            newPercentFrom = this.rateFrom ?: BigDecimal.ZERO,
            newPercentTo = this.rateTo ?: BigDecimal.ZERO,
            approveLevel = this.approve,
            approvePercentTo = this.arTr,
            trackingLink = prepareUrl(
                url = this.trackingLink,
                sub4 = sub4,
                sub5 = sub5,
                strategy = strategy,
            ),
            logo = this.logo,
            id = offerId,
            cpaExid = offerId,
            approveBlocks = when (this.approve) {
                "Очень высокое" -> 5
                "Высокое" -> 4
                "Среднее" -> 3
                "Ниже среднего" -> 2
                else -> 1
            },
            extra = false,
        )
    }

    private fun prepareUrl(
        url: String,
        sub4: String,
        sub5: String,
        strategy: String,
    ): String {
        var url = url
        url += "?aff_sub4=$sub4"
        url += "&aff_sub5=$sub5"
        url += "&strategy=$strategy"
        return url.replace("click", "proxy")
    }
}
