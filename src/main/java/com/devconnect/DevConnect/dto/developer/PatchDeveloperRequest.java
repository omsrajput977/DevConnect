package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request DTO for partial update (PATCH /api/v1/developers/{id}).
 * Tracks which fields were explicitly included in the payload:
 * - Omitted fields remain unchanged.
 * - Explicit null on nullable fields (city, githubUrl, linkedInUrl, yearsOfExperience, skills) clears them.
 * - Explicit null on required fields (name, phoneNumber, email, bio) is rejected with 400 Bad Request.
 */
public class PatchDeveloperRequest {

    private String name;
    private boolean nameSet;

    private String phoneNumber;
    private boolean phoneNumberSet;

    private String email;
    private boolean emailSet;

    private String bio;
    private boolean bioSet;

    private String city;
    private boolean citySet;

    private List<String> skills;
    private boolean skillsSet;

    private String githubUrl;
    private boolean githubUrlSet;

    private String linkedInUrl;
    private boolean linkedInUrlSet;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceSet;

    public PatchDeveloperRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameSet = true;
    }

    public boolean isNameSet() {
        return nameSet;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberSet = true;
    }

    public boolean isPhoneNumberSet() {
        return phoneNumberSet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailSet = true;
    }

    public boolean isEmailSet() {
        return emailSet;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioSet = true;
    }

    public boolean isBioSet() {
        return bioSet;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.citySet = true;
    }

    public boolean isCitySet() {
        return citySet;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsSet = true;
    }

    public boolean isSkillsSet() {
        return skillsSet;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlSet = true;
    }

    public boolean isGithubUrlSet() {
        return githubUrlSet;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlSet = true;
    }

    public boolean isLinkedInUrlSet() {
        return linkedInUrlSet;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceSet = true;
    }

    public boolean isYearsOfExperienceSet() {
        return yearsOfExperienceSet;
    }
}
