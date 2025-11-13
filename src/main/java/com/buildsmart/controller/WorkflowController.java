package com.buildsmart.controller;

import com.buildsmart.entity.SiteReport;
import com.buildsmart.entity.SiteIssue;
import com.buildsmart.entity.Task;
import com.buildsmart.entity.Safety;
import com.buildsmart.service.WorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
@CrossOrigin(origins = "*")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    // ========== PROJECT MANAGER ENDPOINTS ==========
    
    @GetMapping("/project-manager/reports")
    public List<SiteReport> getReportsForProjectManager() {
        return workflowService.getReportsForProjectManagerReview();
    }

    @GetMapping("/project-manager/critical-issues")
    public List<SiteIssue> getCriticalIssuesForProjectManager() {
        return workflowService.getCriticalIssuesForProjectManager();
    }

    @GetMapping("/project-manager/tasks")
    public List<Task> getTasksNeedingProjectManagerAttention() {
        return workflowService.getTasksNeedingProjectManagerAttention();
    }

    @PutMapping("/project-manager/reports/{id}/approve")
    public ResponseEntity<SiteReport> approveReport(@PathVariable Long id) {
        // This would need to be implemented in WorkflowService
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/project-manager/reports/{id}/reject")
    public ResponseEntity<SiteReport> rejectReport(@PathVariable Long id, @RequestBody Map<String, String> request) {
        // This would need to be implemented in WorkflowService
        return ResponseEntity.notFound().build();
    }

    // ========== HR MANAGER ENDPOINTS ==========
    
    @GetMapping("/hr-manager/personnel-issues")
    public List<SiteIssue> getPersonnelIssuesForHR() {
        return workflowService.getPersonnelIssuesForHR();
    }

    @GetMapping("/hr-manager/employee-safety-incidents")
    public List<Safety> getEmployeeSafetyIncidentsForHR() {
        return workflowService.getEmployeeSafetyIncidentsForHR();
    }

    @PostMapping("/hr-manager/worker-attendance-issue")
    public ResponseEntity<SiteIssue> reportWorkerAttendanceIssue(@RequestBody Map<String, String> request) {
        SiteIssue issue = workflowService.reportWorkerAttendanceIssue(
            request.get("reportedBy"),
            request.get("description"),
            Long.parseLong(request.get("projectId"))
        );
        return ResponseEntity.ok(issue);
    }

    @PostMapping("/hr-manager/worker-safety-violation")
    public ResponseEntity<SiteIssue> reportWorkerSafetyViolation(@RequestBody Map<String, String> request) {
        SiteIssue issue = workflowService.reportWorkerSafetyViolation(
            request.get("reportedBy"),
            request.get("description"),
            Long.parseLong(request.getOrDefault("employeeId", "0")),
            Long.parseLong(request.get("projectId"))
        );
        return ResponseEntity.ok(issue);
    }

    // ========== ADMIN COORDINATOR ENDPOINTS ==========
    
    @GetMapping("/admin/material-equipment-issues")
    public List<SiteIssue> getMaterialEquipmentIssuesForAdmin() {
        return workflowService.getMaterialEquipmentIssuesForAdmin();
    }

    @PostMapping("/admin/material-delivery-issue")
    public ResponseEntity<SiteIssue> reportMaterialDeliveryIssue(@RequestBody Map<String, String> request) {
        SiteIssue issue = workflowService.reportMaterialDeliveryIssue(
            request.get("reportedBy"),
            request.get("description"),
            Long.parseLong(request.get("projectId"))
        );
        return ResponseEntity.ok(issue);
    }

    @PostMapping("/admin/document-issue")
    public ResponseEntity<SiteIssue> reportDocumentIssue(@RequestBody Map<String, String> request) {
        SiteIssue issue = workflowService.reportDocumentIssue(
            request.get("reportedBy"),
            request.get("documentType"),
            request.get("description"),
            Long.parseLong(request.get("projectId"))
        );
        return ResponseEntity.ok(issue);
    }

    // ========== SITE MANAGER WORKFLOW ENDPOINTS ==========
    
    @PostMapping("/site-manager/reports/{id}/submit")
    public ResponseEntity<SiteReport> submitReportToProjectManager(@PathVariable Long id) {
        SiteReport report = workflowService.submitReportToProjectManager(id);
        return ResponseEntity.ok(report);
    }

    @PutMapping("/site-manager/tasks/{id}/progress")
    public ResponseEntity<Task> updateTaskProgress(@PathVariable Long id, @RequestBody Map<String, String> request) {
        Task task = workflowService.updateTaskProgress(
            id,
            request.get("status"),
            request.get("progressNotes")
        );
        return ResponseEntity.ok(task);
    }

    @GetMapping("/site-manager/workflow-summary/{projectId}")
    public ResponseEntity<Map<String, Object>> getSiteManagerWorkflowSummary(@PathVariable Long projectId) {
        Map<String, Object> summary = workflowService.getSiteManagerWorkflowSummary(projectId);
        return ResponseEntity.ok(summary);
    }

    // ========== NOTIFICATIONS ENDPOINTS ==========
    
    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>> getStakeholderNotifications() {
        Map<String, Object> notifications = workflowService.getStakeholderNotifications();
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/notifications/project-manager")
    public ResponseEntity<Map<String, Object>> getProjectManagerNotifications() {
        Map<String, Object> notifications = workflowService.getStakeholderNotifications();
        @SuppressWarnings("unchecked")
        Map<String, Object> projectManagerNotifications = (Map<String, Object>) notifications.get("projectManager");
        return ResponseEntity.ok(projectManagerNotifications);
    }

    @GetMapping("/notifications/hr-manager")
    public ResponseEntity<Map<String, Object>> getHRManagerNotifications() {
        Map<String, Object> notifications = workflowService.getStakeholderNotifications();
        @SuppressWarnings("unchecked")
        Map<String, Object> hrManagerNotifications = (Map<String, Object>) notifications.get("hrManager");
        return ResponseEntity.ok(hrManagerNotifications);
    }

    @GetMapping("/notifications/admin-coordinator")
    public ResponseEntity<Map<String, Object>> getAdminCoordinatorNotifications() {
        Map<String, Object> notifications = workflowService.getStakeholderNotifications();
        @SuppressWarnings("unchecked")
        Map<String, Object> adminCoordinatorNotifications = (Map<String, Object>) notifications.get("adminCoordinator");
        return ResponseEntity.ok(adminCoordinatorNotifications);
    }
}
