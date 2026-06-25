package ru.newfintecth.fintech.config.filter

import jakarta.servlet.*
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component

@Component
class FrameOptionsFilter : Filter {
    override fun init(filterConfig: FilterConfig) {}

    override fun doFilter(request: ServletRequest, response: ServletResponse, chain: FilterChain) {
        val httpResponse = response as HttpServletResponse
        httpResponse.setHeader("X-Frame-Options", "ALLOWALL")
        httpResponse.setHeader("Content-Security-Policy", "frame-ancestors *")
        httpResponse.setHeader("Access-Control-Allow-Origin", "*")
        chain.doFilter(request, response)
    }

    override fun destroy() {}
}
