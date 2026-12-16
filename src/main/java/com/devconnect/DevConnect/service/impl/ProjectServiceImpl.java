package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkill(skill.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            return List.of();
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null
                || isBlank(request.getProjectTitle())
                || isBlank(request.getProjectDescription())
                || request.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "projectTitle, projectDescription, and ownerId are required"
            );
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setProjectDescription(request.getProjectDescription().trim());
        project.setProjectOwner(owner);
        project.setGitHubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStack()));

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }

        if (request == null
                || isBlank(request.getProjectTitle())
                || isBlank(request.getProjectDescription())
                || request.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "projectTitle, projectDescription, and ownerId are required"
            );
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));

        existing.setProjectTitle(request.getProjectTitle().trim());
        existing.setProjectDescription(request.getProjectDescription().trim());
        existing.setProjectOwner(owner);
        existing.setGitHubUrl(request.getGithubUrl());
        existing.setTechStack(resolveSkills(request.getTechStack()));

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }

        if (request == null) {
            return toResponse(existing);
        }

        if (request.getProjectTitle() != null) {
            if (request.getProjectTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectTitle cannot be blank");
            }
            existing.setProjectTitle(request.getProjectTitle().trim());
        }
        if (request.getProjectDescription() != null) {
            if (request.getProjectDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectDescription cannot be blank");
            }
            existing.setProjectDescription(request.getProjectDescription().trim());
        }
        if (request.getOwnerId() != null) {
            Developer owner = developerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));
            existing.setProjectOwner(owner);
        }
        if (request.getGithubUrl() != null) {
            existing.setGitHubUrl(request.getGithubUrl());
        }
        if (request.getTechStack() != null) {
            existing.setTechStack(resolveSkills(request.getTechStack()));
        }

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return new ArrayList<>();
        }
        List<Skill> skills = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmed = rawName.trim();
            if (!seen.add(trimmed.toLowerCase())) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed)));
            skills.add(skill);
        }
        return skills;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }
        response.setTechStack(
                project.getTechStack() == null
                        ? List.of()
                        : project.getTechStack().stream().map(Skill::getName).toList()
        );
        response.setGithubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
