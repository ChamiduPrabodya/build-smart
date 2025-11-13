package com.buildsmart.service;

import com.buildsmart.entity.SiteIssue;
import com.buildsmart.entity.Project;
import com.buildsmart.entity.Employee;
import com.buildsmart.repository.SiteIssueRepository;
import com.buildsmart.repository.ProjectRepository;
import com.buildsmart.repository.EmployeeRepository;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SiteIssueService {

    private final SiteIssueRepository siteIssueRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public SiteIssueService(SiteIssueRepository siteIssueRepository, 
                           ProjectRepository projectRepository,
                           EmployeeRepository employeeRepository) {
        this.siteIssueRepository = siteIssueRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<SiteIssue> getAllIssues() {
        return siteIssueRepository.findAllWithProjectAndEmployee();
    }

    public List<SiteIssue> getIssuesByProject(Long projectId) {
        return siteIssueRepository.findByProjectId(projectId);
    }

    public List<SiteIssue> getIssuesByStatus(String status) {
        return siteIssueRepository.findByStatus(status);
    }

    public List<SiteIssue> getIssuesBySeverity(String severity) {
        return siteIssueRepository.findBySeverity(severity);
    }

    public List<SiteIssue> getIssuesByCategory(String category) {
        return siteIssueRepository.findByCategory(category);
    }

    public List<SiteIssue> getOpenIssuesBySeverity(String severity) {
        return siteIssueRepository.findOpenIssuesBySeverity(severity);
    }

    public List<SiteIssue> getRecentIssues(int days) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(days);
        return siteIssueRepository.findRecentIssues(fromDate);
    }

    public SiteIssue getIssueById(Long id) {
        return siteIssueRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Site issue not found with id: " + id));
    }

    public SiteIssue createIssue(SiteIssue issue, Long projectId, Long employeeId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + projectId));
        
        issue.setProject(project);
        
        if (employeeId != null) {
            Employee employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new NoSuchElementException("Employee not found with id: " + employeeId));
            issue.setEmployee(employee);
        }
        
        return siteIssueRepository.save(issue);
    }

    public SiteIssue updateIssue(Long id, SiteIssue issueDetails) {
        SiteIssue issue = getIssueById(id);
        
        issue.setTitle(issueDetails.getTitle());
        issue.setDescription(issueDetails.getDescription());
        issue.setSeverity(issueDetails.getSeverity());
        issue.setStatus(issueDetails.getStatus());
        issue.setCategory(issueDetails.getCategory());
        issue.setReportedBy(issueDetails.getReportedBy());
        issue.setAssignedTo(issueDetails.getAssignedTo());
        issue.setResolution(issueDetails.getResolution());
        issue.setPhotos(issueDetails.getPhotos());
        
        return siteIssueRepository.save(issue);
    }

    public SiteIssue assignIssue(Long id, String assignedTo) {
        SiteIssue issue = getIssueById(id);
        issue.setAssignedTo(assignedTo);
        issue.setStatus("IN_PROGRESS");
        return siteIssueRepository.save(issue);
    }

    public SiteIssue resolveIssue(Long id, String resolution) {
        SiteIssue issue = getIssueById(id);
        issue.setResolution(resolution);
        issue.setStatus("RESOLVED");
        return siteIssueRepository.save(issue);
    }

    public void deleteIssue(Long id) {
        if (!siteIssueRepository.existsById(id)) {
            throw new NoSuchElementException("Site issue not found with id: " + id);
        }
        siteIssueRepository.deleteById(id);
    }

    public List<SiteIssue> getProjectIssuesByStatus(Long projectId, String status) {
        return siteIssueRepository.findByProjectIdAndStatus(projectId, status);
    }

    public Long getIssueCountByStatus(String status) {
        return siteIssueRepository.countByStatus(status);
    }

    public List<Object[]> getIssueCountByCategory() {
        return siteIssueRepository.countIssuesByCategory();
    }
}
