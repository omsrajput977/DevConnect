package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for full replacement (PUT /api/v1/projects/{projectId}).
 * All mutable fields are replaced; omitted optional fields (gitHubUrl, techStack, members) are cleared.
 * Server-controlled fields (projectId, projectCreatedAt) are excluded.
 */
public class UpdateProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private Long projectOwnerId;
    private List<String> techStack;
    private String gitHubUrl;
    private List<ProjectMemberRequest> members;

    public UpdateProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
    }
}
