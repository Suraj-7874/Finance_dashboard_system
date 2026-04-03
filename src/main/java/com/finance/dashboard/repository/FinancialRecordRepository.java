package com.finance.dashboard.repository;

import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    @Query("""
           select r from FinancialRecord r
           where r.active = true
             and (:type is null or r.type = :type)
             and (:category is null or lower(r.category) = lower(:category))
             and (:fromDate is null or r.recordDate >= :fromDate)
             and (:toDate is null or r.recordDate <= :toDate)
           order by r.recordDate desc, r.id desc
           """)
    List<FinancialRecord> search(@Param("type") RecordType type,
                                 @Param("category") String category,
                                 @Param("fromDate") LocalDate fromDate,
                                 @Param("toDate") LocalDate toDate);

    @Query("select coalesce(sum(r.amount), 0) from FinancialRecord r where r.active = true and r.type = :type")
    BigDecimal totalByType(@Param("type") RecordType type);

    @Query("""
           select r.category, coalesce(sum(r.amount), 0)
           from FinancialRecord r
           where r.active = true
           group by r.category
           """)
    List<Object[]> categoryTotals();

    List<FinancialRecord> findTop5ByActiveTrueOrderByRecordDateDescIdDesc();
}
