package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.common.SkillSummaryResponse;
import com.devconnect.DevConnect.dto.project.JoinedProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

public class DeveloperResponse {

    private Long id;
    private String name;
    private String phoneNumber;
    private String email;
    private String bio;
    private String city;
    private List<SkillSummaryResponse> skills;
    private String linkedInUrl;
    private String githubUrl;
    private Double yearsOfExperience;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ProjectSummaryResponse> ownedProjects;
    private List<JoinedProjectSummaryResponse> joinedProjects;

    public DeveloperResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<SkillSummaryResponse> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillSummaryResponse> skills) {
        this.skills = skills;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ProjectSummaryResponse> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<ProjectSummaryResponse> ownedProjects) {
        this.ownedProjects = ownedProjects;
    }

    public List<JoinedProjectSummaryResponse> getJoinedProjects() {
        return joinedProjects;
    }

    public void setJoinedProjects(List<JoinedProjectSummaryResponse> joinedProjects) {
        this.joinedProjects = joinedProjects;
    }
}
