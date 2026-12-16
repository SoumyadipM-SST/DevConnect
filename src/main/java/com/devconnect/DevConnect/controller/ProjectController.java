package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        List<ProjectResponse> projects = projectService.getAllProjects();
        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        ProjectResponse project = projectService.getProjectById(projectId);

        if (project == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(project);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectBySkill(@RequestParam String skill) {
        List<ProjectResponse> projects = projectService.getProjectBySkill(skill);

        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectByDeveloperId(@PathVariable Long developerId) {
        List<ProjectResponse> projects = projectService.getProjectByDeveloperId(developerId);

        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody CreateProjectRequest createProjectRequest) {
        ProjectResponse newProject = projectService.createProject(createProjectRequest);
        if (newProject == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long projectId,
            @RequestBody UpdateProjectRequest updateProjectRequest) {
        ProjectResponse newProject = projectService.replaceProject(projectId, updateProjectRequest);
        if (newProject == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(newProject);
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @RequestBody PatchProjectRequest patchProjectRequest) {
        ProjectResponse newProject = projectService.updateProject(projectId, patchProjectRequest);
        if (newProject == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(newProject);
    }
}
