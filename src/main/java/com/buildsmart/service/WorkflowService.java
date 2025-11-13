package com.buildsmart.service;

import com.buildsmart.entity.SiteReport;
import com.buildsmart.entity.SiteIssue;
import com.buildsmart.entity.Task;
import com.buildsmart.entity.Safety;
import com.buildsmart.repository.SiteReportRepository;
import com.buildsmart.repository.SiteIssueRepository;
import com.buildsmart.repository.TaskRepository;
import com.buildsmart.repository.SafetyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@Transactional
public class WorkflowService {

    private final SiteReportRepository siteReportRepository;
    private final SiteIssueRepository siteIssueRepository;
    private final TaskRepository taskRepository;
    private final SafetyRepository safetyRepository;

    public WorkflowService(SiteReportRepository siteReportRepository,
                          SiteIssueRepository siteIssueRepository,
                          TaskRepository taskRepository,
                          SafetyRepository safetyRepository) {
        this.siteReportRepository = siteReportRepository;
        this.siteIssueRepository = siteIssueRepository;
        this.taskRepository = taskRepository;
        this.safetyRepository = safetyRepository;
    }

    // ========== SITE MANAGER TO PROJECT MANAGER WORKFLOW ==========
    
    /**
     * Get reports that need Project Manager attention
     */
    public List<SiteReport> getReportsForProjectManagerReview() {
        return siteReportRepository.findByStatus("SUBMITTED");
    }

    /**
     * Get critical issues that need immediate Project Manager attention
     */
    public List<SiteIssue> getCriticalIssuesForProjectManager() {
        return siteIssueRepository.findOpenIssuesBySeverity("CRITICAL");
    }

    /**
     * Get tasks that need Project Manager approval or feedback
     */
    public List<Task> getTasksNeedingProjectManagerAttention() {
        return taskRepository.findAll().stream()
                .filter(task -> "DONE".equals(task.getStatus()) || "BLOCKED".equals(task.getStatus()))
                .toList();
    }

    /**
     * Submit site report to Project Manager for review
     */
    public SiteReport submitReportToProjectManager(Long reportId) {
        SiteReport report = siteReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        report.setStatus("SUBMITTED");
        return siteReportRepository.save(report);
    }

    /**
     * Update task progress and notify Project Manager
     */
    public Task updateTaskProgress(Long taskId, String status, String progressNotes) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus(status);
        // Here you could add logic to send notification to Project Manager
        return taskRepository.save(task);
    }

    // ========== SITE MANAGER TO HR MANAGER WORKFLOW ==========
    
    /**
     * Get personnel-related issues for HR Manager
     */
    public List<SiteIssue> getPersonnelIssuesForHR() {
        return siteIssueRepository.findByCategory("PERSONNEL");
    }

    /**
     * Get safety incidents involving employees for HR Manager
     */
    public List<Safety> getEmployeeSafetyIncidentsForHR() {
        return safetyRepository.findByType("Incident").stream()
                .filter(safety -> safety.getEmployee() != null)
                .toList();
    }

    /**
     * Report worker attendance issues to HR
     */
    public SiteIssue reportWorkerAttendanceIssue(String reportedBy, String description, Long projectId) {
        SiteIssue issue = new SiteIssue();
        issue.setTitle("Worker Attendance Issue");
        issue.setDescription(description);
        issue.setSeverity("MEDIUM");
        issue.setCategory("PERSONNEL");
        issue.setStatus("OPEN");
        issue.setReportedBy(reportedBy);
        // Note: Project relationship would need to be set through proper entity lookup
        return siteIssueRepository.save(issue);
    }

    /**
     * Report worker safety violations to HR
     */
    public SiteIssue reportWorkerSafetyViolation(String reportedBy, String description, Long employeeId, Long projectId) {
        SiteIssue issue = new SiteIssue();
        issue.setTitle("Worker Safety Violation");
        issue.setDescription(description);
        issue.setSeverity("HIGH");
        issue.setCategory("SAFETY");
        issue.setStatus("OPEN");
        issue.setReportedBy(reportedBy);
        // Note: Employee and Project relationships would need to be set through proper entity lookup
        return siteIssueRepository.save(issue);
    }

    // ========== SITE MANAGER TO ADMIN COORDINATOR WORKFLOW ==========
    
    /**
     * Get material and equipment issues for Admin Coordinator
     */
    public List<SiteIssue> getMaterialEquipmentIssuesForAdmin() {
        List<SiteIssue> materialIssues = siteIssueRepository.findByCategory("MATERIAL");
        List<SiteIssue> equipmentIssues = siteIssueRepository.findByCategory("EQUIPMENT");
        // Combine both lists
        materialIssues.addAll(equipmentIssues);
        return materialIssues;
    }

    /**
     * Report material delivery issues to Admin Coordinator
     */
    public SiteIssue reportMaterialDeliveryIssue(String reportedBy, String description, Long projectId) {
        SiteIssue issue = new SiteIssue();
        issue.setTitle("Material Delivery Issue");
        issue.setDescription(description);
        issue.setSeverity("MEDIUM");
        issue.setCategory("MATERIAL");
        issue.setStatus("OPEN");
        issue.setReportedBy(reportedBy);
        // Note: Project relationship would need to be set through proper entity lookup
        return siteIssueRepository.save(issue);
    }

    /**
     * Report document-related issues to Admin Coordinator
     */
    public SiteIssue reportDocumentIssue(String reportedBy, String documentType, String description, Long projectId) {
        SiteIssue issue = new SiteIssue();
        issue.setTitle("Document Issue - " + documentType);
        issue.setDescription(description);
        issue.setSeverity("LOW");
        issue.setCategory("QUALITY");
        issue.setStatus("OPEN");
        issue.setReportedBy(reportedBy);
        // Note: Project relationship would need to be set through proper entity lookup
        return siteIssueRepository.save(issue);
    }

    // ========== DASHBOARD AND SUMMARY METHODS ==========
    
    /**
     * Get workflow summary for Site Manager dashboard
     */
    public Map<String, Object> getSiteManagerWorkflowSummary(Long projectId) {
        Map<String, Object> summary = new HashMap<>();
        
        // Reports status
        List<SiteReport> submittedReports = siteReportRepository.findByProjectIdAndStatus(projectId, "SUBMITTED");
        List<SiteReport> draftReports = siteReportRepository.findByProjectIdAndStatus(projectId, "DRAFT");
        
        // Issues status
        List<SiteIssue> openIssues = siteIssueRepository.findByProjectIdAndStatus(projectId, "OPEN");
        List<SiteIssue> criticalIssues = siteIssueRepository.findOpenIssuesBySeverity("CRITICAL");
        
        // Tasks status
        List<Task> pendingTasks = taskRepository.findAll().stream()
                .filter(task -> task.getProject() != null && task.getProject().getId().equals(projectId) && "NEW".equals(task.getStatus()))
                .toList();
        List<Task> inProgressTasks = taskRepository.findAll().stream()
                .filter(task -> task.getProject() != null && task.getProject().getId().equals(projectId) && "IN_PROGRESS".equals(task.getStatus()))
                .toList();
        
        summary.put("submittedReports", submittedReports.size());
        summary.put("draftReports", draftReports.size());
        summary.put("openIssues", openIssues.size());
        summary.put("criticalIssues", criticalIssues.size());
        summary.put("pendingTasks", pendingTasks.size());
        summary.put("inProgressTasks", inProgressTasks.size());
        
        return summary;
    }

    /**
     * Get notifications for different stakeholders
     */
    public Map<String, Object> getStakeholderNotifications() {
        Map<String, Object> notifications = new HashMap<>();
        
        // Project Manager notifications
        notifications.put("projectManager", Map.of(
            "pendingReports", siteReportRepository.findByStatus("SUBMITTED").size(),
            "criticalIssues", siteIssueRepository.findOpenIssuesBySeverity("CRITICAL").size(),
            "tasksNeedingApproval", taskRepository.findAll().stream()
                    .filter(task -> "DONE".equals(task.getStatus()) || "BLOCKED".equals(task.getStatus()))
                    .toList().size()
        ));
        
        // HR Manager notifications
        notifications.put("hrManager", Map.of(
            "personnelIssues", siteIssueRepository.findByCategory("PERSONNEL").size(),
            "safetyIncidents", safetyRepository.findByType("Incident").size()
        ));
        
        // Admin Coordinator notifications
        notifications.put("adminCoordinator", Map.of(
            "materialIssues", siteIssueRepository.findByCategory("MATERIAL").size(),
            "equipmentIssues", siteIssueRepository.findByCategory("EQUIPMENT").size()
        ));
        
        return notifications;
    }
}
