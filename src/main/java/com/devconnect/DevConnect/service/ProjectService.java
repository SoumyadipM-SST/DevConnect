package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectResponse> getProjectBySkill(String skill);

    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest createProjectRequest);

    ProjectResponse replaceProject(Long projectId, UpdateProjectRequest updateProjectRequest);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest patchProjectRequest);
}
