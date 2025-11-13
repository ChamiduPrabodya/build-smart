package com.buildsmart.service;

import com.buildsmart.entity.Project;
import com.buildsmart.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<Project> getAll() {
        return projectRepository.findAll();
    }

    public Project getById(Long id) {
        return projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Project not found"));
    }

    public Project create(Project p) {
        return projectRepository.save(p);
    }

    public Project update(Long id, Project updated) {
        Project existing = getById(id);
        existing.setName(updated.getName());
        existing.setLocation(updated.getLocation());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setBudget(updated.getBudget());
        existing.setTotalBudget(updated.getTotalBudget());
        existing.setStatus(updated.getStatus());
        existing.setDescription(updated.getDescription());
        return projectRepository.save(existing);
    }

    public void delete(Long id) {
        projectRepository.deleteById(id);
    }

    public List<Project> list() {
        return getAll();
    }

    public Project get(Long id) {
        return getById(id);
    }

    public Project updateStatus(Long id, String status) {
        Project project = getById(id);
        project.setStatus(status);
        return projectRepository.save(project);
    }
}
