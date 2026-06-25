package ru.newfintecth.fintech.config.property

import org.springframework.boot.context.properties.ConfigurationProperties
import ru.nemodev.platform.core.integration.http.config.RestClientProperties

@ConfigurationProperties("fintech")
class FintechProperties(
    val integration: FintechIntegration
) {
    data class FintechIntegration (
        val http: RestClientProperties
    )
}
