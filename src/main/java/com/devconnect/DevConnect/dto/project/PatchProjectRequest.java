package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for partial update (PATCH /api/v1/projects/{projectId}).
 * Tracks which fields were explicitly provided in the payload:
 * - Omitted fields remain unchanged.
 * - Explicit null on nullable fields (gitHubUrl, techStack, members) clears them.
 * - Explicit null on required fields (projectTitle, projectDescription, projectOwnerId) is rejected with 400 Bad Request.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private boolean projectTitleSet;

    private String projectDescription;
    private boolean projectDescriptionSet;

    private Long projectOwnerId;
    private boolean projectOwnerIdSet;

    private List<String> techStack;
    private boolean techStackSet;

    private String gitHubUrl;
    private boolean gitHubUrlSet;

    private List<ProjectMemberRequest> members;
    private boolean membersSet;

    public PatchProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleSet = true;
    }

    public boolean isProjectTitleSet() {
        return projectTitleSet;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionSet = true;
    }

    public boolean isProjectDescriptionSet() {
        return projectDescriptionSet;
    }

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
        this.projectOwnerIdSet = true;
    }

    public boolean isProjectOwnerIdSet() {
        return projectOwnerIdSet;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackSet = true;
    }

    public boolean isTechStackSet() {
        return techStackSet;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlSet = true;
    }

    public boolean isGitHubUrlSet() {
        return gitHubUrlSet;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
        this.membersSet = true;
    }

    public boolean isMembersSet() {
        return membersSet;
    }
}
