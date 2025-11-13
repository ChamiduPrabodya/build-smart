package com.buildsmart.service;

import com.buildsmart.entity.SiteReport;
import com.buildsmart.entity.Project;
import com.buildsmart.repository.SiteReportRepository;
import com.buildsmart.repository.ProjectRepository;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SiteReportService {

    private final SiteReportRepository siteReportRepository;
    private final ProjectRepository projectRepository;

    public SiteReportService(SiteReportRepository siteReportRepository, ProjectRepository projectRepository) {
        this.siteReportRepository = siteReportRepository;
        this.projectRepository = projectRepository;
    }

    public List<SiteReport> getAllReports() {
        return siteReportRepository.findAllWithProject();
    }

    public List<SiteReport> getReportsByProject(Long projectId) {
        return siteReportRepository.findByProjectId(projectId);
    }

    public List<SiteReport> getReportsByAuthor(String author) {
        return siteReportRepository.findByAuthor(author);
    }

    public List<SiteReport> getReportsByStatus(String status) {
        return siteReportRepository.findByStatus(status);
    }

    public List<SiteReport> getRecentReports(int days) {
        LocalDate fromDate = LocalDate.now().minusDays(days);
        return siteReportRepository.findRecentReports(fromDate);
    }

    public SiteReport getReportById(Long id) {
        return siteReportRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Site report not found with id: " + id));
    }

    public SiteReport createReport(SiteReport report, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + projectId));
        
        report.setProject(project);
        report.setReportDate(LocalDate.now());
        report.setStatus("DRAFT");
        
        return siteReportRepository.save(report);
    }

    public SiteReport updateReport(Long id, SiteReport reportDetails) {
        SiteReport report = getReportById(id);
        
        report.setAuthor(reportDetails.getAuthor());
        report.setSummary(reportDetails.getSummary());
        report.setDetailedReport(reportDetails.getDetailedReport());
        report.setStatus(reportDetails.getStatus());
        report.setPhotos(reportDetails.getPhotos());
        report.setAttachments(reportDetails.getAttachments());
        
        return siteReportRepository.save(report);
    }

    public SiteReport submitReport(Long id) {
        SiteReport report = getReportById(id);
        report.setStatus("SUBMITTED");
        return siteReportRepository.save(report);
    }

    public void deleteReport(Long id) {
        if (!siteReportRepository.existsById(id)) {
            throw new NoSuchElementException("Site report not found with id: " + id);
        }
        siteReportRepository.deleteById(id);
    }

    public List<SiteReport> getProjectReportsByStatus(Long projectId, String status) {
        return siteReportRepository.findByProjectIdAndStatus(projectId, status);
    }
}
