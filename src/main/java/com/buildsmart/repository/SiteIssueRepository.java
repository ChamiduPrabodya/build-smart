package com.buildsmart.repository;

import com.buildsmart.entity.SiteIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SiteIssueRepository extends JpaRepository<SiteIssue, Long> {

    List<SiteIssue> findByProjectId(Long projectId);

    List<SiteIssue> findByStatus(String status);

    List<SiteIssue> findBySeverity(String severity);

    List<SiteIssue> findByCategory(String category);

    List<SiteIssue> findByReportedBy(String reportedBy);

    List<SiteIssue> findByAssignedTo(String assignedTo);

    @Query("SELECT si FROM SiteIssue si WHERE si.project.id = :projectId AND si.status = :status")
    List<SiteIssue> findByProjectIdAndStatus(@Param("projectId") Long projectId, @Param("status") String status);

    @Query("SELECT si FROM SiteIssue si WHERE si.severity = :severity AND si.status IN ('OPEN', 'IN_PROGRESS')")
    List<SiteIssue> findOpenIssuesBySeverity(@Param("severity") String severity);

    @Query("SELECT si FROM SiteIssue si WHERE si.createdAt >= :fromDate ORDER BY si.createdAt DESC")
    List<SiteIssue> findRecentIssues(@Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT si FROM SiteIssue si JOIN FETCH si.project LEFT JOIN FETCH si.employee WHERE si.id = :id")
    SiteIssue findByIdWithProjectAndEmployee(@Param("id") Long id);

    @Query("SELECT si FROM SiteIssue si JOIN FETCH si.project LEFT JOIN FETCH si.employee ORDER BY si.createdAt DESC")
    List<SiteIssue> findAllWithProjectAndEmployee();

    @Query("SELECT COUNT(si) FROM SiteIssue si WHERE si.status = :status")
    Long countByStatus(@Param("status") String status);

    @Query("SELECT si.category, COUNT(si) FROM SiteIssue si GROUP BY si.category")
    List<Object[]> countIssuesByCategory();
}
