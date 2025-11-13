package com.buildsmart.service;

import com.buildsmart.entity.Task;
import com.buildsmart.entity.Project;
import com.buildsmart.repository.TaskRepository;
import com.buildsmart.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    public List<Task> getAll() {
        return taskRepository.findAll();
    }

    public Task getById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new RuntimeException("Task not found"));
    }

    public List<Task> getByProjectId(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public Task create(Task task) {
        return taskRepository.save(task);
    }

    public Task createForProject(Long projectId, Task task) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        task.setProject(project);
        return taskRepository.save(task);
    }

    public Task update(Long id, Task updated) {
        Task existing = getById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setDueDate(updated.getDueDate());
        existing.setAssignedTo(updated.getAssignedTo());
        existing.setStatus(updated.getStatus());
        return taskRepository.save(existing);
    }

    public void delete(Long id) {
        taskRepository.deleteById(id);
    }

    public Task updateStatus(Long id, String status) {
        Task task = getById(id);
        task.setStatus(status);
        return taskRepository.save(task);
    }
}
