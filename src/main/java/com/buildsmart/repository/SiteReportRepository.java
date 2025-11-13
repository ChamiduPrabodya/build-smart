package com.buildsmart.repository;

import com.buildsmart.entity.SiteReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SiteReportRepository extends JpaRepository<SiteReport, Long> {

    List<SiteReport> findByProjectId(Long projectId);

    List<SiteReport> findByAuthor(String author);

    List<SiteReport> findByStatus(String status);

    List<SiteReport> findByReportDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT sr FROM SiteReport sr WHERE sr.project.id = :projectId AND sr.status = :status")
    List<SiteReport> findByProjectIdAndStatus(@Param("projectId") Long projectId, @Param("status") String status);

    @Query("SELECT sr FROM SiteReport sr WHERE sr.reportDate >= :fromDate ORDER BY sr.reportDate DESC")
    List<SiteReport> findRecentReports(@Param("fromDate") LocalDate fromDate);

    @Query("SELECT sr FROM SiteReport sr JOIN FETCH sr.project WHERE sr.id = :id")
    SiteReport findByIdWithProject(@Param("id") Long id);

    @Query("SELECT sr FROM SiteReport sr JOIN FETCH sr.project ORDER BY sr.createdAt DESC")
    List<SiteReport> findAllWithProject();
}
