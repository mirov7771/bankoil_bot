package ru.newfintecth.fintech.config.integration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.nemodev.platform.core.integration.http.factory.RestClientFactory
import ru.newfintecth.fintech.config.property.FintechProperties

@Configuration(proxyBeanMethods = false)
class FintechIntegrationConfig {
    @Bean
    fun fintechRestClient(
        properties: FintechProperties,
        restClientFactory: RestClientFactory
    ) = restClientFactory.create(properties.integration.http)
}
