package ru.newfintecth.fintech.config.property

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(
    RenderProperties::class,
    FintechProperties::class,
)
class PropertyConfig
