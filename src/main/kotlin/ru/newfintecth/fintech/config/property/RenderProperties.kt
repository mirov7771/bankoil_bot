package ru.newfintecth.fintech.config.property

import org.springframework.boot.context.properties.ConfigurationProperties
import ru.nemodev.platform.core.integration.http.config.RestClientProperties

@ConfigurationProperties("render")
class RenderProperties(
    val integration: RenderIntegration
) {
    data class RenderIntegration (
        val http: RestClientProperties
    )
}
