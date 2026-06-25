package ru.newfintecth.fintech.service

import org.springframework.stereotype.Service
import ru.nemodev.platform.core.logging.sl4j.Loggable
import ru.newfintecth.fintech.database.model.TelegramUserEntity
import ru.newfintecth.fintech.database.repository.TelegramUserRepository
import java.time.LocalDateTime
import java.util.UUID

interface UserService {
    fun getOrCreateUser(
        tgId: Long,
        userName: String?,
        firstName: String?,
        lastName: String?
    ): TelegramUserEntity

    fun updatePhoneAndSchedule(
        tgId: Long,
        mobilePhone: String
    )

    fun setWaitingForPhone(
        tgId: Long,
        waiting: Boolean
    )

    fun getUsersForScheduledNotifications(): List<TelegramUserEntity>

    fun updateScheduleStatus(tgId: Long, schedule: Boolean)

    fun getUserScheduleStatus(tgId: Long): Boolean

    fun setWaitingForInn(tgId: Long, waiting: Boolean)

    fun updateInn(tgId: Long, inn: String)

    fun updateIncome(tgId: Long, income: String)

    fun updateOutcome(tgId: Long, outcome: String)

    fun setWaitingForOutcome(tgId: Long, waiting: Boolean)

    fun setWaitingForIncome(tgId: Long, waiting: Boolean)

    fun getUserByTgId(tgId: Long): TelegramUserEntity?
}

@Service
class UserServiceImpl (
    private val telegramUserRepository: TelegramUserRepository
): UserService {

    companion object: Loggable

    override fun getOrCreateUser(
        tgId: Long,
        userName: String?,
        firstName: String?,
        lastName: String?
    ): TelegramUserEntity {
        return telegramUserRepository.findByTgId(tgId) ?: run {
            val user = TelegramUserEntity(
                tgId = tgId,
                userName = userName,
                firstName = firstName,
                lastName = lastName,
                schedule = false,
                waitingForPhone = false,
                waitingForIncome = false,
                waitingForOutcome = false,
                waitingForInn = false,
                id = UUID.randomUUID(),
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now(),
            ).apply { isNew = true }
            telegramUserRepository.save(user)
        }
    }

    override fun updatePhoneAndSchedule(
        tgId: Long,
        mobilePhone: String
    ) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.mobileUsers = mobilePhone
            it.schedule = true
            it.waitingForPhone = false
            telegramUserRepository.save(it)
            logInfo { "✅ Пользователь $tgId обновлен: телефон=$mobilePhone, schedule=true" }
        }
    }

    override fun setWaitingForPhone(
        tgId: Long,
        waiting: Boolean
    ) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.waitingForPhone = waiting
            telegramUserRepository.save(it)
        }
    }

    override fun getUsersForScheduledNotifications(): List<TelegramUserEntity> {
        return telegramUserRepository.findByMobileUsersIsNotNullAndScheduleTrue()
    }

    override fun updateScheduleStatus(tgId: Long, schedule: Boolean) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.schedule = schedule
            telegramUserRepository.save(it)
        }
    }

    override fun getUserScheduleStatus(tgId: Long): Boolean {
        return telegramUserRepository.findByTgId(tgId)?.schedule ?: false
    }

    override fun setWaitingForInn(tgId: Long, waiting: Boolean) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.waitingForInn = waiting
            telegramUserRepository.save(it)
        }
    }

    override fun updateInn(tgId: Long, inn: String) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.inn = inn
            it.waitingForInn = false
            telegramUserRepository.save(it)
        }
    }

    override fun updateIncome(tgId: Long, income: String) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.income = try {
                income.toLong()
            } catch (_: Exception) {
                0L
            }
            it.waitingForIncome = false
            telegramUserRepository.save(it)
        }
    }

    override fun updateOutcome(tgId: Long, outcome: String) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.outcome =  try {
                outcome.toLong()
            } catch (_: Exception) {
                0L
            }
            it.waitingForOutcome = false
            telegramUserRepository.save(it)
        }
    }

    override fun setWaitingForOutcome(tgId: Long, waiting: Boolean) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.waitingForOutcome = waiting
            telegramUserRepository.save(it)
        }
    }

    override fun setWaitingForIncome(tgId: Long, waiting: Boolean) {
        val user = telegramUserRepository.findByTgId(tgId)
        user?.let {
            it.waitingForIncome = waiting
            telegramUserRepository.save(it)
        }
    }

    override fun getUserByTgId(tgId: Long): TelegramUserEntity? = telegramUserRepository.findByTgId(tgId)
}
