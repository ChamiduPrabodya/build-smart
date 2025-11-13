package com.buildsmart.controller;

import com.buildsmart.entity.Project;
import com.buildsmart.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller   // <--- Use @Controller (not @RestController)
public class ProjectFormController {

    private final ProjectService service;

    public ProjectFormController(ProjectService service) {
        this.service = service;
    }

    // Matches: <form action="/createProject" method="POST">
    @PostMapping("/createProject")
    public RedirectView createProject(
            @RequestParam String projectName,
            @RequestParam String projectLocation,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam BigDecimal projectBudget,
            @RequestParam String projectStatus,
            @RequestParam(required = false) String projectDescription
    ) {
        Project project = new Project();
        project.setName(projectName);
        project.setLocation(projectLocation);
        project.setStartDate(startDate);
        project.setEndDate(endDate);
        project.setBudget(projectBudget);
        project.setTotalBudget(projectBudget); // Set both budget fields
        project.setStatus(projectStatus);
        project.setDescription(projectDescription);

        service.create(project);

        // Redirect back to project list page after saving
        return new RedirectView("/projects.html?created=1");
    }
}
