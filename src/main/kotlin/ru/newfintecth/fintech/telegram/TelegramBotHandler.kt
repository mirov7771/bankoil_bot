package ru.newfintecth.fintech.telegram

import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationListener
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.stereotype.Component
import org.telegram.telegrambots.bots.TelegramLongPollingBot
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppInfo
import org.telegram.telegrambots.meta.exceptions.TelegramApiException
import org.springframework.scheduling.annotation.Scheduled
import org.telegram.telegrambots.meta.TelegramBotsApi
import org.telegram.telegrambots.meta.api.methods.ActionType
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession
import ru.nemodev.platform.core.extensions.isNotNullOrEmpty
import ru.nemodev.platform.core.logging.sl4j.Loggable
import ru.newfintecth.fintech.controller.dto.OfferDto
import ru.newfintecth.fintech.service.OffersService
import ru.newfintecth.fintech.service.UserService
import java.time.LocalDate
import kotlin.text.buildString

@Component
class TelegramBot(
    @param:Value("\${telegram.bot.token}") private val botToken: String,
    private val userService: UserService,
    private val offersService: OffersService,
    private val renderIntegration: RenderIntegration,
    private val fintechIntegration: FintechIntegration
) : TelegramLongPollingBot() {

    companion object: Loggable

    override fun getBotUsername(): String = "FinanceAdvisorBot"

    override fun getBotToken(): String = botToken

    override fun onUpdateReceived(update: Update) {
        try {
            if (update.hasMessage() && update.message.hasText()) {
                handleMessage(update)
            } else if (update.hasCallbackQuery()) {
                handleCallback(update)
            }
        } catch (e: Exception) {
            logError(e) {
                "Ошибка при обработке обновления"
            }
        }
    }

    private fun handleMessage(update: Update) {
        val message = update.message
        val chatId = message.chatId.toString()
        val text = message.text
        val tgId = message.from.id

        val user = userService.getOrCreateUser(
            tgId = tgId,
            userName = message.from.userName,
            firstName = message.from.firstName,
            lastName = message.from.lastName
        )

        logInfo { "chatId - $chatId, tgId - $tgId: $text" }
        if (chatId == "-5160846966" && !text.equals("статистика", ignoreCase = true)) {
            return
        }

        when {
            text == "/start" -> {
                sendMainMenu(chatId, tgId)
            }
            text == "/schedule" || text == "🤖 ИИ-подбор" -> {
                sendMessage(chatId, "📱 Введите номер телефона и наш умный бот будет присылать вам лучшие предложения на рынке каждый день :)")
                userService.setWaitingForPhone(tgId, true)
            }
            text == "/disable_schedule" || text == "🤖 Отключить ИИ-подбор" -> disableSchedule(chatId, tgId)
            text == "/top_zaim" || text == "🔥 Топ займ сегодня!" -> {
                processTopZaim(chatId, tgId)
            }
            text == "/debt" || text.contains("задолж", ignoreCase = true) -> {
                startDebtCheck(chatId, tgId)
            }
            text == "/credit_potential" || text.contains("кредитный потенциал", ignoreCase = true) || text == "💳 Мой кредитный потенциал" -> {
                startCreditPotential(chatId, tgId)
            }
            text.equals("статистика", ignoreCase = true) -> {
                startStatistic(chatId)
            }
            user.waitingForInn -> {
                processInnCheck(chatId, tgId, text)
            }
            user.waitingForPhone -> {
                savePhoneNumber(chatId, tgId, text)
            }
            user.waitingForIncome -> {
                processIncomeSelection(chatId, tgId, text)
            }
            user.waitingForOutcome -> {
                processOutcomeSelection(chatId, tgId, text)
            }
            else -> {
                sendMessage(chatId, "❓ Используйте /start для начала работы")
            }
        }
    }

    private fun startStatistic(chatId: String) {
        val message = offersService.getStatistic(LocalDate.now())
        sendMessage(chatId, message)
    }

    private fun handleCallback(update: Update) {
        val callbackQuery = update.callbackQuery
        val chatId = callbackQuery.message.chatId.toString()
        val data = callbackQuery.data
        val tgId = callbackQuery.from.id

        when {
            data.startsWith("offer_") -> {
                val trackingLink = data.substringAfter("offer_")
                sendMessage(chatId, "🔗 Переход по ссылке: $trackingLink")
            }
            data == "schedule" -> {
                sendMessage(chatId, "📱 Введите номер телефона в формате 79641234567 и наш умный бот будет присылать вам лучшие предложения на рынке каждый день :)")
                userService.setWaitingForPhone(tgId, true)
            }
            data == "disable_schedule" -> disableSchedule(chatId, tgId)
            data == "top_zaim" -> {
                processTopZaim(chatId, tgId)
            }
            data == "debt" -> {
                startDebtCheck(chatId, tgId)
            }
            data == "credit_potential" -> {
                startCreditPotential(chatId, tgId)
            }
            data.startsWith("income_") -> {
                val incomeValue = data.substringAfter("income_")
                processIncomeSelection(chatId, tgId, incomeValue)
            }
            data.startsWith("outcome_") -> {
                val outcomeValue = data.substringAfter("outcome_")
                processOutcomeSelection(chatId, tgId, outcomeValue)
            }
            else -> {
                logWarn { "Неизвестный callback: $data" }
            }
        }

        val answer = org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery()
        answer.callbackQueryId = callbackQuery.id
        try {
            execute(answer)
        } catch (e: TelegramApiException) {
            logWarn(e) {
                "Не удалось ответить на callback"
            }
        }
    }

    private fun startCreditPotential(chatId: String, tgId: Long) {
        sendChatAction(chatId)
        userService.setWaitingForIncome(tgId, true)

        val keyboard = InlineKeyboardMarkup()
        val keyboardRows = mutableListOf<List<InlineKeyboardButton>>()

        keyboardRows.add(
            listOf(
                InlineKeyboardButton().apply {
                    text = "💰 До 50 тыс"
                    callbackData = "income_50"
                },
                InlineKeyboardButton().apply {
                    text = "💰 от 50 до 300 тыс"
                    callbackData = "income_300"
                }
            )
        )
        keyboardRows.add(
            listOf(
                InlineKeyboardButton().apply {
                    text = "💰 от 300 до 500 тыс"
                    callbackData = "income_500"
                },
                InlineKeyboardButton().apply {
                    text = "💰 свыше 500 тыс"
                    callbackData = "income_1000"
                }
            )
        )

        keyboard.keyboard = keyboardRows

        val message = SendMessage()
        message.chatId = chatId
        message.text = "💳 *Мой кредитный потенциал*\n\nУкажите вашу сумму доходов в месяц и мы рассчитаем ваш кредитный потенциал и подберем лучшие займы индивидуально под вас!\n\n*Ваш ежемесячный доход:*"
        message.parseMode = "Markdown"
        message.replyMarkup = keyboard

        try {
            execute(message)
        } catch (e: TelegramApiException) {
            logError(e) { "Ошибка при отправке выбора дохода" }
        }
    }

    private fun processIncomeSelection(chatId: String, tgId: Long, incomeValue: String) {
        sendChatAction(chatId)
        userService.updateIncome(tgId, incomeValue)
        userService.setWaitingForOutcome(tgId, true)

        val keyboard = InlineKeyboardMarkup()
        val keyboardRows = mutableListOf<List<InlineKeyboardButton>>()

        keyboardRows.add(
            listOf(
                InlineKeyboardButton().apply {
                    text = "✅ 0 рублей"
                    callbackData = "outcome_0"
                }
            )
        )
        keyboardRows.add(
            listOf(
                InlineKeyboardButton().apply {
                    text = "📉 до 100 тыс"
                    callbackData = "outcome_100"
                }
            )
        )
        keyboardRows.add(
            listOf(
                InlineKeyboardButton().apply {
                    text = "⚠️ свыше 100 тыс"
                    callbackData = "outcome_500"
                }
            )
        )

        keyboard.keyboard = keyboardRows

        val message = SendMessage()
        message.chatId = chatId
        message.text = "💳 *Мой кредитный потенциал*\n\nОтлично, остался последний шаг!\n\n*Ваши расходы в месяц на другие займы/кредиты/кредитки:*"
        message.parseMode = "Markdown"
        message.replyMarkup = keyboard

        try {
            execute(message)
        } catch (e: TelegramApiException) {
            logError(e) { "Ошибка при отправке выбора расходов" }
        }
    }

    private fun processOutcomeSelection(chatId: String, tgId: Long, outcomeValue: String) {
        sendChatAction(chatId)

        userService.updateOutcome(tgId, outcomeValue)

        val user = userService.getUserByTgId(tgId)
        val income = user?.income ?: 0L
        val outcome = user?.outcome ?: 0L

        val scoringResult = fintechIntegration.scoring(income, outcome)

        val resultMessage = when (scoringResult) {
            "APPROVE" -> "✅ *У вас идеальный кредитный потенциал - 100%!*\n\nВаши шансы на одобрение максимальны! Вы можете рассчитывать на лучшие условия по кредитам и займам."
            "APPROVE_WITH_LIMIT" -> "⚠️ *У вас хороший кредитный потенциал - 90%*\n\nВозможно одобрение с ограничением по сумме. Рекомендуем внимательно выбирать предложение."
            "MANUAL_REVIEW" -> "🔄 *У вас средний кредитный потенциал - 70%*\n\nВозможно одобрение с ограничением по сумме и ручной проверкой верификаторами. Не отчаивайтесь, у нас есть подходящие предложения!"
            "DECLINE" -> "📊 *У вас низкий кредитный потенциал - 70%* :(\n\nК сожалению, шансы на одобрение снижены. Рекомендуем начать с небольших займов для улучшения кредитной истории."
            else -> "❓ Не удалось рассчитать кредитный потенциал. Пожалуйста, попробуйте позже."
        }

        val fullMessage = buildString {
            appendLine("💳 *Результат расчета кредитного потенциала*")
            appendLine()
            appendLine("📊 Ваш доход: ${formatMoney(income)} ₽/мес")
            appendLine("📉 Ваши расходы: ${formatMoney(outcome)} ₽/мес")
            appendLine()
            appendLine(resultMessage)
            appendLine()
        }

        sendMessage(chatId, fullMessage)

        val offersResponse = offersService.getOffers("zaim", tgId.toString(), true, scoringResult)
        val offers = offersResponse.offers

        if (offers.isEmpty()) {
            sendMainMenu(chatId, tgId)
            return
        }

        val topZaim = offers.first()
        sendTopOffer(chatId, topZaim, "🎯 *Подобрали для вас одобренный займ с учетом вашего кредитного потенциала*")
    }

    private fun formatMoney(amount: Long): String {
        return when {
            amount >= 1000 -> "${amount / 1000} тыс"
            else -> amount.toString()
        }
    }

    private fun startDebtCheck(chatId: String, tgId: Long) {
        sendChatAction(chatId)
        userService.setWaitingForInn(tgId, true)
        sendMessage(chatId, "🔍 *Проверка задолженностей*\n\nВведите ваш ИНН (12 цифр) и мы проверим ваши задолженности в официальных базах ведомств")
    }

    private fun processInnCheck(chatId: String, tgId: Long, input: String) {
        sendChatAction(chatId)

        val cleanedInn = input.replace(Regex("[^0-9]"), "")

        if (cleanedInn.length != 12) {
            sendMessage(chatId, "❌ *Неверный формат ИНН*\n\nИНН должен содержать ровно 12 цифр. Пожалуйста, введите корректный ИНН.")
            return
        }

        userService.updateInn(tgId, cleanedInn)

        val hasDebts = checkDebtsByInn(cleanedInn)

        val responseMessage = if (hasDebts.isNotNullOrEmpty()) {
            buildString {
                appendLine("⚠️ *Найдены задолженности*")
                appendLine()
                appendLine(hasDebts)
                appendLine()
                appendLine("Рекомендуем уточнить информацию на сайте ФНС или ФССП.")
            }
        } else {
            buildString {
                appendLine("✅ *Задолженности отсутствуют*")
                appendLine()
                appendLine("По вашему ИНН $cleanedInn задолженностей не найдено.")
                appendLine("Проверка проведена по данным:")
                appendLine("• Федеральной налоговой службы")
                appendLine("• Федеральной службы судебных приставов")
                appendLine()
                appendLine("Информация актуальна на текущую дату.")
            }
        }

        sendMessage(chatId, responseMessage)
        sendMainMenu(chatId, tgId)
    }

    private fun checkDebtsByInn(inn: String): String? {
        val debt = fintechIntegration.debt(inn)
        val message = debt?.message ?: ""
        if (debt?.legalCase == null || message.contains("не найден", ignoreCase = true)) {
            return null
        }
        val buildString = StringBuilder()
        buildString.appendLine(message)
        if (debt.snils.isNotNullOrEmpty()) {
            buildString.appendLine("СНИЛС: ${debt.snils}")
        }
        if (debt.fio.isNotNullOrEmpty()) {
            buildString.appendLine("ФИО: ${debt.fio}")
        }
        if (debt.region.isNotNullOrEmpty()) {
            buildString.appendLine("Регион: ${debt.region}")
        }
        if (debt.legalCase.number.isNotNullOrEmpty()) {
            buildString.appendLine("Дело: ${debt.legalCase.number}")
        }
        if (debt.legalCase.description.isNotNullOrEmpty()) {
            buildString.appendLine(debt.legalCase.description)
        }
        if (debt.legalCase.managerFio.isNotNullOrEmpty()) {
            buildString.appendLine("Ответственный: ${debt.legalCase.managerFio}")
        }
        return buildString.toString()
    }

    private fun disableSchedule(chatId: String, tgId: Long) {
        sendChatAction(chatId)
        userService.updateScheduleStatus(tgId, false)
        sendMessage(chatId, "❌ ИИ-подбор отключен. Вы больше не будете получать ежедневные предложения.")
        sendMainMenu(chatId, tgId)
    }

    private fun processTopZaim(chatId: String, tgId: Long) {
        sendChatAction(chatId)

        val offersResponse = offersService.getOffers("zaim", tgId.toString(), true)
        val offers = offersResponse.offers

        if (offers.isEmpty()) {
            sendMessage(chatId, "😔 К сожалению, предложений пока нет")
            return
        }
        val topZaim = offers.first()
        sendTopOffer(chatId, topZaim, "🔥 *Топовый займ с наилучшим одобрением сегодня*")
    }

    private fun sendTopOffer(chatId: String, offer: OfferDto, header: String) {
        val keyboard = InlineKeyboardMarkup()
        val buttons = mutableListOf<InlineKeyboardButton>()

        val messageText = buildString {
            appendLine(header)
            appendLine()
            appendLine("💰 *${offer.displayName}*")
            appendLine(offer.banner ?: "Займ онлайн")
            appendLine("Сумма: до ${String.format("%,d", offer.newSumTo)} ₽")
            appendLine("Срок: до ${String.format("%,d", offer.newTermTo)} дней")
            appendLine("📊 *Одобрение: ${offer.approveLevel ?: "Высокое"}*")
        }

        val message = SendMessage()
        message.chatId = chatId
        message.text = messageText
        message.parseMode = "Markdown"
        message.replyMarkup = keyboard
        message.disableWebPagePreview = true

        buttons.add(
            InlineKeyboardButton().apply {
                text = "✅ Получить"
                url = offer.trackingLink
            }
        )

        keyboard.keyboard = listOf(buttons)

        try {
            execute(message)
        } catch (e: TelegramApiException) {
            logError(e) { "Ошибка отправки топ займа" }
        }
    }

    private fun sendOffersList(chatId: String, offers: List<OfferDto>) {
        if (offers.isEmpty()) {
            sendMessage(chatId, "😔 К сожалению, предложений пока нет")
            return
        }

        logInfo {
            "$chatId - Старт отображения ${offers.size} оферов"
        }

        offers.forEach { sendOffer(it, chatId) }

        logInfo {
            "$chatId - Конец отображения ${offers.size} оферов"
        }
    }

    private fun sendOffer(offer: OfferDto, chatId: String) {
        val keyboard = InlineKeyboardMarkup()
        val buttons = mutableListOf<InlineKeyboardButton>()

        val emoji = when (offer.type) {
            "zaim" -> "💰"
            "credit" -> "\uD83D\uDCB5"
            "card" -> "\uD83D\uDCB3"
            "deposit" -> "\uD83C\uDFE6"
            "insurance" -> "\uD83D\uDEDF"
            else -> "📄"
        }

        val messageText = buildString {
            appendLine("$emoji *${offer.displayName}*")
            if (offer.newSumTo > 1000)
                appendLine("Сумма: до ${String.format("%,d", offer.newSumTo)} ₽")
            if (offer.banner.isNotNullOrEmpty())
                appendLine("${offer.banner}")
        }

        val message = SendMessage()
        message.chatId = chatId
        message.text = messageText
        message.parseMode = "Markdown"
        message.replyMarkup = keyboard
        message.disableWebPagePreview = true

        buttons.add(
            InlineKeyboardButton().apply {
                text = "✅ Получить"
                url = offer.trackingLink
            }
        )

        keyboard.keyboard = listOf(buttons)

        try {
            logInfo { "$chatId - Send $messageText" }
            execute(message)
        } catch (e: TelegramApiException) {
            logError(e) { "Ошибка отправки: ${e.message}" }
        }
    }

    private fun savePhoneNumber(chatId: String, tgId: Long, phone: String) {
        sendChatAction(chatId)
        val phoneRegex = Regex("^\\+?[0-9]{10,15}$")
        if (!phoneRegex.matches(phone.replace(" ", ""))) {
            sendMessage(chatId, "❌ Пожалуйста, введите корректный номер телефона (только цифры, от 10 до 15 цифр)")
            return
        }

        userService.updatePhoneAndSchedule(tgId, phone)
        sendMessage(chatId, "✅ Спасибо! Теперь вы будете получать лучшие предложения каждый день")
        sendMainMenu(chatId, tgId)
    }

    private fun sendMainMenu(chatId: String, tgId: Long) {
        sendChatAction(chatId)
        val scheduleStatus = userService.getUserScheduleStatus(tgId)
        val buttonsAi = if (scheduleStatus) {
            listOf(
                InlineKeyboardButton().apply {
                    text = "🤖 Отключить ИИ-подбор"
                    callbackData = "disable_schedule"
                }
            )
        } else {
            listOf(
                InlineKeyboardButton().apply {
                    text = "🤖 ИИ-подбор"
                    callbackData = "schedule"
                }
            )
        }

        val keyboard = InlineKeyboardMarkup().apply {
            keyboard = listOf(
                listOf(
                    InlineKeyboardButton().apply {
                        text = "💰 Займы"
                        webApp = WebAppInfo().apply {
                            url = "https://finans1.ru/api/offers/html?product=zaim&limit=12&type=bez-otkaza&marker=fin_helper"
                        }
                    },
                    InlineKeyboardButton().apply {
                        text = "\uD83D\uDCB5 Кредиты"
                        webApp = WebAppInfo().apply {
                            url = "https://finans1.ru/api/offers/html?product=credits&limit=20&marker=fin_helper"
                        }
                    }
                ),
                listOf(
                    InlineKeyboardButton().apply {
                        text = "\uD83D\uDCB3 Карты"
                        webApp = WebAppInfo().apply {
                            url = "https://finans1.ru/api/offers/html?product=cards&limit=30&marker=fin_helper"
                        }
                    },
                    InlineKeyboardButton().apply {
                        text = "\uD83C\uDFE6 Вклады"
                        webApp = WebAppInfo().apply {
                            url = "https://finans1.ru/api/offers/html?product=deposits&limit=20&marker=fin_helper"
                        }
                    }
                ),
                listOf(
                    InlineKeyboardButton().apply {
                        text = "\uD83D\uDEDF Страхование"
                        webApp = WebAppInfo().apply {
                            url = "https://finans1.ru/api/offers/html?product=insurance&limit=20&marker=fin_helper"
                        }
                    },
                    InlineKeyboardButton().apply {
                        text = "\uD83E\uDDD1\u200D\uD83D\uDCBB Ищу работу"
                        webApp = WebAppInfo().apply {
                            url = "https://finans1.ru/api/offers/html?product=hr&limit=20&marker=fin_helper"
                        }
                    }
                ),
                listOf(
                    InlineKeyboardButton().apply {
                        text = "🔥 Топ займ сегодня!"
                        callbackData = "top_zaim"
                    }
                ),
                listOf(
                    InlineKeyboardButton().apply {
                        text = "🔍 Проверить задолженности"
                        callbackData = "debt"
                    }
                ),
                listOf(
                    InlineKeyboardButton().apply {
                        text = "💳 Мой кредитный потенциал"
                        callbackData = "credit_potential"
                    }
                ),
                listOf(
                    InlineKeyboardButton().apply {
                        text = "\uD83D\uDCB8 Моя кредитная история"
                        url = "https://finans1.ru/api/redirect/click/e8edd460-efe9-47f5-9207-f9e836fbec48"
                    }
                ),
                buttonsAi
            )
        }

        val message = SendMessage().apply {
            this.chatId = chatId
            text = "🎯 Чем могу помочь?"
            parseMode = "Markdown"
            replyMarkup = keyboard
        }

        try {
            execute(message)
        } catch (e: TelegramApiException) {
            logError(e) {
                "Ошибка при отправке главного меню"
            }
        }
    }

    private fun sendMessage(chatId: String, text: String) {
        sendChatAction(chatId)
        val message = SendMessage(chatId, text)
        message.parseMode = "Markdown"
        try {
            execute(message)
        } catch (e: TelegramApiException) {
            logError(e) {
                "Ошибка при отправке сообщения"
            }
        }
    }

    fun sendOfferToUser(chatId: String, offer: OfferDto) {
        sendOffersList(chatId, listOf(offer))
    }

    @Scheduled(cron = "0 0 9 * * *")
    fun sendDailyOffers() {
        logInfo { "🕘 Запуск ежедневной рассылки в 9:00 MSK" }

        val users = userService.getUsersForScheduledNotifications()
        logInfo { "Найдено пользователей для рассылки: ${users.size}" }

        users.forEach { user ->
            try {
                val offers = offersService.getOffers(tgId = user.tgId.toString(), top = false).offers
                if (offers.isNotEmpty()) {
                    sendMessage(user.tgId.toString(), "📊 *Актуальная подборка займов на сегодня*")
                    offers.take(3).forEach { offer ->
                        sendOfferToUser(user.tgId.toString(), offer)
                        Thread.sleep(250)
                    }
                    logInfo { "✅ Отправлены предложения пользователю ${user.tgId}" }
                } else {
                    logWarn { "Нет предложений для пользователя ${user.tgId}" }
                }
            } catch (e: Exception) {
                logError(e) {
                    "❌ Ошибка при отправке предложения пользователю ${user.tgId}"
                }
            }
        }

        logInfo { "✅ Ежедневная рассылка завершена" }
    }

    @Scheduled(cron = "0 0/1 * * * *")
    @PostConstruct
    fun ping() {
        val pingStatus = renderIntegration.ping()
        logInfo {
            "PingStatus: $pingStatus"
        }
    }

    private fun sendChatAction(chatId: String) {
        try {
            val chatAction = SendChatAction()
            chatAction.chatId = chatId
            chatAction.setAction(ActionType.TYPING)
            execute(chatAction)
        } catch (e: TelegramApiException) {
            logWarn(e) { "Не удалось отправить статус" }
        }
    }
}

@Component
class BotInitializer(
    private val telegramBot: TelegramBot
) : ApplicationListener<ContextRefreshedEvent> {
    companion object: Loggable

    override fun onApplicationEvent(event: ContextRefreshedEvent) {
        try {
            val telegramBotsApi = TelegramBotsApi(DefaultBotSession::class.java)
            telegramBotsApi.registerBot(telegramBot)
            logInfo{"✅ Telegram Bot успешно зарегистрирован!"}
        } catch (e: TelegramApiException) {
            logError(e) { "❌ Ошибка при регистрации бота" }
        }
    }
}
