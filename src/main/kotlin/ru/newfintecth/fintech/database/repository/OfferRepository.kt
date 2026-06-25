package ru.newfintecth.fintech.database.repository

import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.ListCrudRepository
import org.springframework.stereotype.Repository
import ru.newfintecth.fintech.database.model.OfferEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface OfferRepository: ListCrudRepository<OfferEntity, UUID> {
    @Query("""
        select * 
          from offer_entity
         where type = :type                              
           and enabled
     order by epc desc, 
              payout desc,
              ar_tr desc,
              acr_cr desc                         
    """)
    fun findAllOffers(type: String): List<OfferEntity>

    @Query("""
    select distinct aff_sub2
      from activity_entity
     where aff_sub5 != ''
       and aff_sub8 != ''
       and action = 'click'
       and created_at >= :dateFrom
       and (aff_sub5 = :sub5 or aff_sub8 = :sub8)   
    """)
    fun findActivitiesBySub(
        sub5: String,
        sub8: String,
        dateFrom: LocalDateTime
    ): List<String>

    @Query("""
   select count(*)
     from activity_entity ae 
    where created_at > :date
      and action = 'show'
      and ae.aff_sub2 = 'comebacker'  
    """)
    fun findShowsComebacker(date: LocalDate): Int?

    @Query("""
   select count(*)
     from activity_entity ae 
    where created_at > :date
      and action = 'show'
      and ae.aff_sub2 != 'comebacker'  
    """)
    fun findShowsReject(date: LocalDate): Int?

    @Query("""
select count(*)
  from activity_entity ae 
 where created_at > :date
   and action = 'click'
    """)
    fun findAllClicks(date: LocalDate): Int?

    @Query("""
select count(*)
  from activity_entity ae 
 where created_at > :date
   and action = 'click' 
   and ae.aff_sub4 = 'bankoil'        
    """)
    fun findAllClicksSite(date: LocalDate): Int?

    @Query("""
select count(*)
  from activity_entity ae 
 where created_at > :date
   and action = 'click'    
   and ae.aff_sub = 'comebacker'        
    """)
    fun findAllClicksComebacker(date: LocalDate): Int?

    @Query("""
select count(*)
  from activity_entity ae 
 where created_at > :date
   and action = 'click'    
   and ae.aff_sub != 'comebacker'
   and ae.aff_sub4 != 'bankoil'        
    """)
    fun findAllClicksReject(date: LocalDate): Int?

    @Query("""
 select count(*)
  from post_back_event pbe 
 where created_at > :date
    """)
    fun findAllLeads(date: LocalDate): Int?

    @Query("""
select count(*)
  from post_back_event pbe 
 where created_at > :date
   and status = 'approved'
    """)
    fun findAllApprovedLeads(date: LocalDate): Int?

    @Query("""
select sum(payout) 
  from offers_approve_leads   
 where date = :date
    """)
    fun findPayout(date: LocalDate): BigDecimal?

    @Query("""
select count(*)
  from post_back_event pbe 
 where created_at > :date
   and status = 'approved'
   and aff_sub4 = 'bankoil'
    """)
    fun findSiteLeads(date: LocalDate): Int?

    @Query("""
select count(*) 
  from post_back_event 
 where created_at > :date
   and aff_sub4 != 'bankoil' 
   and aff_sub = 'comebacker'
   and status = 'approved'
    """)
    fun findComebackerLeads(date: LocalDate): Int?

    @Query("""
select count(*)
  from post_back_event 
 where created_at > :date
   and aff_sub4 != 'bankoil' 
   and COALESCE(aff_sub, '') != 'comebacker'
   and status = 'approved'
    """)
    fun findRejectLeads(date: LocalDate): Int?
}
