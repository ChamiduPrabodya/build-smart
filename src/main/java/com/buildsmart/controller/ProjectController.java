package com.buildsmart.controller;

import com.buildsmart.entity.Project;
import com.buildsmart.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects") // base path: /projects
@CrossOrigin // enable CORS for your frontend
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<Project> list() {
        return projectService.getAll();
    }

    @GetMapping("/{id}")
    public Project get(@PathVariable Long id) {
        return projectService.getById(id);
    }

    @PostMapping
    public Project create(@RequestBody Project p) {
        return projectService.create(p);
    }

    @PutMapping("/{id}")
    public Project update(@PathVariable Long id, @RequestBody Project p) {
        return projectService.update(id, p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
