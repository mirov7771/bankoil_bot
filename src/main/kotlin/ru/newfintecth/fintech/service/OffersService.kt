package ru.newfintecth.fintech.service

import org.springframework.stereotype.Service
import ru.nemodev.platform.core.logging.sl4j.Loggable
import ru.newfintecth.fintech.controller.dto.OfferRs
import ru.newfintecth.fintech.database.repository.OfferRepository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

interface OffersService {
    fun getOffers(
        type: String? = null,
        tgId: String,
        top: Boolean,
        decision: String? = null
    ): OfferRs

    fun getStatistic(date: LocalDate): String
}

@Service
class OffersServiceImpl(
    private val offersRepository: OfferRepository,
): OffersService {

    companion object: Loggable {
        private const val DEFAULT_URL_STRATEGY = "leadgid"
    }

    override fun getOffers(type: String?, tgId: String, top: Boolean, decision: String?): OfferRs {
        var items = offersRepository.findAllOffers(type ?: "zaim").map { it.toDto(
            sub4 = "finans",
            sub5 = tgId,
            strategy = DEFAULT_URL_STRATEGY
        ) }

        if (type != "zaim")
            return OfferRs(if (items.size < 10) items.shuffled() else items.shuffled().take(6))

        val activities = offersRepository.findActivitiesBySub(
            sub5 = tgId,
            sub8 = "",
            dateFrom = LocalDate.now().atStartOfDay().minusDays(1),
        )

        val exceptOffers = mutableListOf<String>()
        if (activities.isNotEmpty()) {
            exceptOffers.addAll(activities)
        }

        if (exceptOffers.isNotEmpty()) {
            items = items.filter { it.slug !in exceptOffers }
        }

        if (!top) {
            items = items.shuffled().take((3..8).random())
        } else {
            if (decision != null) {
                items.forEach { it.approveLevel = "Очень высокое" }
                items = items.shuffled()
            } else {
                items = items.filter { it.approveLevel != null && (it.approveLevel?.contains("выс", true) == true) }
            }
        }

        return OfferRs(items)
    }

    override fun getStatistic(date: LocalDate): String {
        val showComebacker = offersRepository.findShowsComebacker(date) ?: 0
        val showReject = offersRepository.findShowsReject(date) ?: 0
        val clicks = offersRepository.findAllClicks(date) ?: 0
        val clicksSite = offersRepository.findAllClicksSite(date) ?: 0
        val clicksComebacker = offersRepository.findAllClicksComebacker(date) ?: 0
        val clicksReject = offersRepository.findAllClicksReject(date) ?: 0

        val titleInfo = "Статистика на ${date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}"

        val clicksInfo = "\uD83D\uDCFA Показы\nкамбекер - $showComebacker\nотказная - $showReject\n\n⏩ Клики\nвсе - $clicks\nсайт - $clicksSite\nкамбекер - $clicksComebacker\nотказная - $clicksReject"

        val leads = offersRepository.findAllLeads(date) ?: 0
        val leadsApproved = offersRepository.findAllApprovedLeads(date) ?: 0
        val leadsPayout = offersRepository.findPayout(date) ?: BigDecimal.ZERO
        val leadsSite = offersRepository.findSiteLeads(date) ?: BigDecimal.ZERO
        val leadsComebacker = offersRepository.findComebackerLeads(date) ?: BigDecimal.ZERO
        val leadsReject = offersRepository.findRejectLeads(date) ?: BigDecimal.ZERO

        val leadsInfo = "✅ Конверсии\nвсего - $leads\nуспешные -  $leadsApproved :\n-сайт - $leadsSite\n-камбекер - $leadsComebacker\n-отказная - $leadsReject"

        val payoutInfo = "\uD83D\uDCB0 Доход - $leadsPayout руб."

        val code = "```"

        return "$code\n\n$titleInfo\n\n$clicksInfo\n\n$leadsInfo\n\n$payoutInfo\n$code"
    }
}
