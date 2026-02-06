package com.internal.agro.repository;

import com.internal.agro.entity.TransactionLog;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionLogRepository extends JpaRepository<TransactionLog, Long> {
    
    List<TransactionLog> findByFarmerOrderByCreatedAtDesc(FarmerProfile farmer);
    
    Page<TransactionLog> findByFarmerOrderByCreatedAtDesc(FarmerProfile farmer, Pageable pageable);
    
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM TransactionLog t WHERE t.farmer = :farmer")
    Double sumAmountByFarmer(@Param("farmer") FarmerProfile farmer);
    
    @Query("SELECT COALESCE(SUM(t.commission), 0) FROM TransactionLog t WHERE t.farmer = :farmer")
    Double sumCommissionByFarmer(@Param("farmer") FarmerProfile farmer);
    
    @Query("SELECT COUNT(t) FROM TransactionLog t WHERE t.farmer = :farmer")
    Long countByFarmer(@Param("farmer") FarmerProfile farmer);
    
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM TransactionLog t WHERE t.farmer = :farmer AND t.createdAt BETWEEN :start AND :end")
    Double sumAmountByFarmerAndPeriod(@Param("farmer") FarmerProfile farmer, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT COALESCE(SUM(t.commission), 0) FROM TransactionLog t WHERE t.farmer = :farmer AND t.createdAt BETWEEN :start AND :end")
    Double sumCommissionByFarmerAndPeriod(@Param("farmer") FarmerProfile farmer, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    List<TransactionLog> findByFarmerAndCreatedAtBetweenOrderByCreatedAtDesc(FarmerProfile farmer, LocalDateTime start, LocalDateTime end);
}
