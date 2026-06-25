package ru.newfintecth.fintech.database.repository

import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.ListCrudRepository
import org.springframework.stereotype.Repository
import ru.newfintecth.fintech.database.model.TelegramUserEntity

@Repository
interface TelegramUserRepository: ListCrudRepository<TelegramUserEntity, Long> {
    @Query("""
        select *
          from telegram_users
         where tg_id = :tgId
         order by created_at desc
         limit 1
    """)
    fun findByTgId(tgId: Long): TelegramUserEntity?

    @Query("""
        select *
          from telegram_users
         where schedule
           and mobile_users is not null
         order by created_at desc         
    """)
    fun findByMobileUsersIsNotNullAndScheduleTrue(): List<TelegramUserEntity>
}
