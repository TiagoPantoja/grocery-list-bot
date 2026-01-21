package com.example.demo.infrastructure.configuration

import com.example.demo.infrastructure.telegram.ShoppingBot

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.telegram.telegrambots.meta.TelegramBotsApi
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession

@Configuration
class BotConfiguration {

    @Bean
    fun telegramBotsApi(shoppingBot: ShoppingBot): TelegramBotsApi {
        val botsApi = TelegramBotsApi(DefaultBotSession::class.java)
        botsApi.registerBot(shoppingBot)
        return botsApi
    }
}