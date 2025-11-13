package com.buildsmart.controller;

import com.buildsmart.entity.Safety;
import com.buildsmart.entity.SiteIssue;
import com.buildsmart.entity.SiteReport;
import com.buildsmart.entity.Task;
import com.buildsmart.repository.SafetyRepository;
import com.buildsmart.service.SiteReportService;
import com.buildsmart.service.SiteIssueService;
import com.buildsmart.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/site")
@CrossOrigin(origins = "*")
public class SiteManagerController {

    private final SiteReportService siteReportService;
    private final SiteIssueService siteIssueService;
    private final TaskService taskService;
    private final SafetyRepository safetyRepository;

    public SiteManagerController(SiteReportService siteReportService, 
                                SiteIssueService siteIssueService,
                                TaskService taskService,
                                SafetyRepository safetyRepository) {
        this.siteReportService = siteReportService;
        this.siteIssueService = siteIssueService;
        this.taskService = taskService;
        this.safetyRepository = safetyRepository;
    }

    // ========== TASK MANAGEMENT ==========
    @GetMapping("/tasks")
    public List<Task> getTasks() {
        return taskService.getAll();
    }

    @GetMapping("/tasks/{id}")
    public Task getTask(@PathVariable Long id) {
        return taskService.getById(id);
    }

    @PostMapping("/tasks")
    public Task createTask(@RequestBody Task task) {
        return taskService.create(task);
    }

    @PutMapping("/tasks/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody Task task) {
        return taskService.update(id, task);
    }

    @PutMapping("/tasks/{id}/status")
    public Task updateTaskStatus(@PathVariable Long id, @RequestParam String status) {
        return taskService.updateStatus(id, status);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ========== SITE REPORTS ==========
    @GetMapping("/reports")
    public List<SiteReport> getReports() {
        return siteReportService.getAllReports();
    }

    @GetMapping("/reports/{id}")
    public SiteReport getReport(@PathVariable Long id) {
        return siteReportService.getReportById(id);
    }

    @PostMapping("/reports")
    public SiteReport createReport(@RequestBody SiteReport report) {
        // Default to project ID 1 for now - can be made dynamic later
        return siteReportService.createReport(report, 1L);
    }

    @PutMapping("/reports/{id}")
    public SiteReport updateReport(@PathVariable Long id, @RequestBody SiteReport report) {
        return siteReportService.updateReport(id, report);
    }

    @PutMapping("/reports/{id}/submit")
    public SiteReport submitReport(@PathVariable Long id) {
        return siteReportService.submitReport(id);
    }

    @DeleteMapping("/reports/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        siteReportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }

    // ========== SITE ISSUES ==========
    @GetMapping("/issues")
    public List<SiteIssue> getIssues() {
        return siteIssueService.getAllIssues();
    }

    @GetMapping("/issues/{id}")
    public SiteIssue getIssue(@PathVariable Long id) {
        return siteIssueService.getIssueById(id);
    }

    @PostMapping("/issues")
    public SiteIssue createIssue(@RequestBody SiteIssue issue) {
        // Default to project ID 1 and no employee for now - can be made dynamic later
        return siteIssueService.createIssue(issue, 1L, null);
    }

    @PutMapping("/issues/{id}")
    public SiteIssue updateIssue(@PathVariable Long id, @RequestBody SiteIssue issue) {
        return siteIssueService.updateIssue(id, issue);
    }

    @PutMapping("/issues/{id}/assign")
    public SiteIssue assignIssue(@PathVariable Long id, @RequestParam String assignedTo) {
        return siteIssueService.assignIssue(id, assignedTo);
    }

    @PutMapping("/issues/{id}/resolve")
    public SiteIssue resolveIssue(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String resolution = request.get("resolution");
        return siteIssueService.resolveIssue(id, resolution);
    }

    @DeleteMapping("/issues/{id}")
    public ResponseEntity<Void> deleteIssue(@PathVariable Long id) {
        siteIssueService.deleteIssue(id);
        return ResponseEntity.noContent().build();
    }

    // ========== SAFETY MANAGEMENT ==========
    @GetMapping("/safety")
    public List<Safety> getSafetyRecords() {
        return safetyRepository.findAllWithEmployeeInfo();
    }

    @GetMapping("/safety/{id}")
    public ResponseEntity<Safety> getSafetyRecord(@PathVariable Long id) {
        Optional<Safety> safety = safetyRepository.findById(id);
        return safety.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/safety")
    public Safety createSafetyRecord(@RequestBody Safety safety) {
        return safetyRepository.save(safety);
    }

    @PutMapping("/safety/{id}")
    public ResponseEntity<Safety> updateSafetyRecord(@PathVariable Long id, @RequestBody Safety safetyDetails) {
        Optional<Safety> optionalSafety = safetyRepository.findById(id);
        if (optionalSafety.isPresent()) {
            Safety safety = optionalSafety.get();
            safety.setType(safetyDetails.getType());
            safety.setDescription(safetyDetails.getDescription());
            safety.setDate(safetyDetails.getDate());
            safety.setStatus(safetyDetails.getStatus());
            safety.setEmployee(safetyDetails.getEmployee());
            safety.setProjectId(safetyDetails.getProjectId());
            return ResponseEntity.ok(safetyRepository.save(safety));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/safety/{id}")
    public ResponseEntity<Void> deleteSafetyRecord(@PathVariable Long id) {
        if (safetyRepository.existsById(id)) {
            safetyRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ========== DASHBOARD STATS ==========
    @GetMapping("/dashboard/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        
        // Get task count
        long totalTasks = taskService.getAll().size();
        stats.put("totalTasks", totalTasks);
        
        // Get open issues count
        long openIssues = siteIssueService.getIssuesByStatus("OPEN").size();
        stats.put("openIssues", openIssues);
        
        // Get pending reports count
        long pendingReports = siteReportService.getReportsByStatus("DRAFT").size();
        stats.put("pendingReports", pendingReports);
        
        // Get recent issues (last 7 days)
        long recentIssues = siteIssueService.getRecentIssues(7).size();
        stats.put("recentIssues", recentIssues);
        
        return stats;
    }
}