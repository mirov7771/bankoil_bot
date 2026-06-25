package ru.newfintecth.fintech.telegram

import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import ru.nemodev.platform.core.logging.sl4j.Loggable
import ru.newfintecth.fintech.telegram.dto.ClientRequest
import ru.newfintecth.fintech.telegram.dto.DebtRs
import ru.newfintecth.fintech.telegram.dto.ScoreResponse

interface FintechIntegration {
    fun debt(inn: String): DebtRs?
    fun scoring(income: Long, outcome: Long): String
}

@Component
class FintechIntegrationImpl (
    private val fintechRestClient: RestClient,
) : FintechIntegration {

    companion object: Loggable {
        private const val DEBT_URL = "/client/debt"
        private const val SCORING_URL = "/client/scoring"
    }

    override fun debt(inn: String): DebtRs? {
        return try {
            fintechRestClient.get()
                .uri(DEBT_URL) { it.queryParam("inn", inn).build() }
                .retrieve()
                .toEntity(DebtRs::class.java)
                .body
        } catch (e: Exception) {
            logError(e) { "Ошибка получения задолженности по $inn" }
            null
        }
    }

    override fun scoring(income: Long, outcome: Long): String {
        return try {
            fintechRestClient.post()
                .uri(SCORING_URL)
                .body(ClientRequest(
                    income = income * 1000,
                    monthlyDebt = (outcome * 1000).div(2),
                ))
                .retrieve()
                .toEntity(ScoreResponse::class.java)
                .body?.decision?.name ?: "APPROVE_WITH_LIMIT"
        } catch (e: Exception) {
            logError(e) { "Ошибка скоринга" }
            "APPROVE_WITH_LIMIT"
        }
    }
}
