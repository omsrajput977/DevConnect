package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;

public class JoinedProjectSummaryResponse {

    private Long projectId;
    private String projectTitle;
    private ProjectMemberRole role;

    public JoinedProjectSummaryResponse() {}

    public JoinedProjectSummaryResponse(Long projectId, String projectTitle, ProjectMemberRole role) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.role = role;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
