package ru.newfintecth.fintech.config.integration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.nemodev.platform.core.integration.http.factory.RestClientFactory
import ru.newfintecth.fintech.config.property.RenderProperties

@Configuration(proxyBeanMethods = false)
class RenderIntegrationConfig {
    @Bean
    fun renderRestClient(
        properties: RenderProperties,
        restClientFactory: RestClientFactory
    ) = restClientFactory.create(properties.integration.http)
}
