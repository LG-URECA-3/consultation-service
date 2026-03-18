package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationResult;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

import java.time.Instant;
import java.util.List;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Consultation c
           set c.agentId = :agentId,
               c.statusCode = :inProgress,
               c.startedAt = :now
         where c.consultationId = :consultationId
           and c.statusCode = :waiting
    """)
    int assignIfWaiting(@Param("consultationId") Long consultationId,
                        @Param("agentId") Long agentId,
                        @Param("now") Instant now,
                        @Param("waiting") ConsultationStatus waiting,
                        @Param("inProgress") ConsultationStatus inProgress);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Consultation c
           set c.finalResultCode = :finalResultCode,
               c.statusCode = :done,
               c.endedAt = :now
         where c.consultationId = :consultationId
           and c.statusCode = :inProgress
    """)
    int endIfInProgress(@Param("consultationId") Long consultationId,
                        @Param("finalResultCode") ConsultationResult finalResultCode,
                        @Param("now") Instant now,
                        @Param("inProgress") ConsultationStatus inProgress,
                        @Param("done") ConsultationStatus done);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Consultation c
           set c.statusCode = :canceled,
               c.updatedAt = :now
         where c.consultationId = :consultationId
           and c.statusCode = :waiting
    """)
    int cancelIfWaiting(@Param("consultationId") Long consultationId,
                        @Param("now") Instant now,
                        @Param("waiting") ConsultationStatus waiting,
                        @Param("canceled") ConsultationStatus canceled);

    @Query("""
        select c
          from Consultation c
         where (:customerId is null or c.customerId = :customerId)
           and (:agentId is null or c.agentId = :agentId)
           and (:status is null or c.statusCode = :status)
           and (:start is null or c.startedAt >= :start)
           and (:end is null or c.startedAt <= :end)
         order by c.consultationId desc
    """)
    List<Consultation> search(@Param("customerId") Long customerId,
                              @Param("agentId") Long agentId,
                              @Param("status") ConsultationStatus status,
                              @Param("start") Instant start,
                              @Param("end") Instant end);

    List<Consultation> findTop5ByCustomerIdAndStatusCodeOrderByEndedAtDescConsultationIdDesc(Long customerId, ConsultationStatus statusCode);

    long countByCustomerIdAndStatusCode(Long customerId, ConsultationStatus statusCode);

    @Query("select max(c.endedAt) from Consultation c where c.customerId = :customerId and c.statusCode = :statusCode")
    java.util.Optional<Instant> findMaxEndedAtByCustomerIdAndStatusCode(@Param("customerId") Long customerId, @Param("statusCode") ConsultationStatus statusCode);

    List<Consultation> findAllByConsultationIdIn(java.util.Collection<Long> consultationIds);

    @Query(
        value = """
            select
                c.consultationId as consultationId,
                c.customerId as customerId,
                cu.name as customerName,
                cast(c.productLineCode as string) as consultationCategory,
                r.summaryText as summaryText,
                c.agentId as agentId,
                c.statusCode as statusCode,
                c.startedAt as startedAt,
                c.endedAt as endedAt,
                c.parentConsultationId as parentConsultationId,
                case when r.recordId is not null then true else false end as recordExists
            from Consultation c
            left join team.sangbu3jo.coremodule.customer.domain.Customer cu
                on cu.customerId = c.customerId
            left join team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord r
                on r.consultationId = c.consultationId
            where (:start is null or c.startedAt >= :start)
              and (:end is null or c.startedAt <= :end)
              and (
                    :keyword is null
                    or cast(c.consultationId as string) like concat('%', :keyword, '%')
                    or lower(coalesce(cu.name, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(r.summaryText, '')) like lower(concat('%', :keyword, '%'))
                  )
              and (:myOnly = false or c.agentId = :loginUserId)
              and (:reconsultOnly = false or c.parentConsultationId is not null)
              and (
                    :recordPendingOnly = false
                    or (
                        c.statusCode = :done
                        and r.recordId is null
                    )
                  )
            order by c.consultationId desc
        """,
        countQuery = """
            select count(c)
            from Consultation c
            left join team.sangbu3jo.coremodule.customer.domain.Customer cu
                on cu.customerId = c.customerId
            left join team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord r
                on r.consultationId = c.consultationId
            where (:start is null or c.startedAt >= :start)
              and (:end is null or c.startedAt <= :end)
              and (
                    :keyword is null
                    or cast(c.consultationId as string) like concat('%', :keyword, '%')
                    or lower(coalesce(cu.name, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(r.summaryText, '')) like lower(concat('%', :keyword, '%'))
                  )
              and (:myOnly = false or c.agentId = :loginUserId)
              and (:reconsultOnly = false or c.parentConsultationId is not null)
              and (
                    :recordPendingOnly = false
                    or (
                        c.statusCode = :done
                        and r.recordId is null
                    )
                  )
        """
    )
    Page<AdminConsultationListRowView> searchAdminConsultations(@Param("keyword") String keyword,
                                                                @Param("start") Instant start,
                                                                @Param("end") Instant end,
                                                                @Param("loginUserId") Long loginUserId,
                                                                @Param("myOnly") boolean myOnly,
                                                                @Param("reconsultOnly") boolean reconsultOnly,
                                                                @Param("recordPendingOnly") boolean recordPendingOnly,
                                                                @Param("done") ConsultationStatus done,
                                                                Pageable pageable);
}