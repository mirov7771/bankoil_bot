package ru.newfintecth.fintech.telegram

import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

interface RenderIntegration {
    fun ping(): Int
}

@Component
class RenderIntegrationImpl(
    private val renderRestClient: RestClient
) : RenderIntegration {
    override fun ping() =
        renderRestClient.get()
            .retrieve()
            .toBodilessEntity()
            .statusCode
            .value()
}
