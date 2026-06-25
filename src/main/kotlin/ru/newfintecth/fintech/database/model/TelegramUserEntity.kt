package ru.newfintecth.fintech.database.model

import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import ru.nemodev.platform.core.db.entity.AbstractEntity
import java.time.LocalDateTime
import java.util.UUID

@Table("telegram_users")
class TelegramUserEntity (
    id: UUID,
    createdAt: LocalDateTime,
    updatedAt: LocalDateTime,
    @Column("tg_id")
    val tgId: Long,

    @Column("user_name")
    var userName: String? = null,

    @Column("first_name")
    var firstName: String? = null,

    @Column("last_name")
    var lastName: String? = null,

    @Column("mobile_users")
    var mobileUsers: String? = null,

    @Column("schedule")
    var schedule: Boolean = false,

    @Column("waiting_for_phone")
    var waitingForPhone: Boolean = false,

    @Column("waiting_for_inn")
    var waitingForInn: Boolean = false,

    @Column("inn")
    var inn: String? = null,

    @Column("income")
    var income: Long? = null,

    @Column("outcome")
    var outcome: Long? = null,

    @Column("waiting_for_income")
    var waitingForIncome: Boolean = false,

    @Column("waiting_for_outcome")
    var waitingForOutcome: Boolean = false,
): AbstractEntity<UUID>(id)
