package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.SkillSummaryResponse;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.dto.project.JoinedProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequest request, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setPhoneNumber(request.getPhoneNumber().trim());
        developer.setEmail(request.getEmail().trim());
        developer.setBio(request.getBio().trim());
        developer.setCity(trimToNull(request.getCity()));
        developer.setGithubInURL(trimToNull(request.getGithubUrl()));
        developer.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skills);
        return developer;
    }

    public void applyFullUpdate(Developer existing, UpdateDeveloperRequest request, List<Skill> skills) {
        existing.setName(request.getName().trim());
        existing.setPhoneNumber(request.getPhoneNumber().trim());
        existing.setEmail(request.getEmail().trim());
        existing.setBio(request.getBio().trim());
        existing.setCity(trimToNull(request.getCity()));
        existing.setGithubInURL(trimToNull(request.getGithubUrl()));
        existing.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(skills);
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(toSkillSummaries(developer.getSkills()));
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setGithubUrl(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        response.setOwnedProjects(toOwnedProjectSummaries(developer.getOwnedProjects()));
        response.setJoinedProjects(toJoinedProjectSummaries(developer.getJoinedProjects()));
        return response;
    }

    public DeveloperSummaryResponse toSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getGithubInURL()
        );
    }

    public List<SkillSummaryResponse> toSkillSummaries(List<Skill> skills) {
        if (skills == null) {
            return Collections.emptyList();
        }
        return skills.stream()
                .map(skill -> new SkillSummaryResponse(skill.getId(), skill.getName(), skill.getCategory()))
                .toList();
    }

    private List<ProjectSummaryResponse> toOwnedProjectSummaries(List<Project> ownedProjects) {
        if (ownedProjects == null) {
            return Collections.emptyList();
        }
        return ownedProjects.stream()
                .map(project -> new ProjectSummaryResponse(
                        project.getProjectId(),
                        project.getProjectTitle(),
                        project.getGitHubUrl()
                ))
                .toList();
    }

    private List<JoinedProjectSummaryResponse> toJoinedProjectSummaries(List<ProjectMember> joinedProjects) {
        if (joinedProjects == null) {
            return Collections.emptyList();
        }
        return joinedProjects.stream()
                .map(member -> new JoinedProjectSummaryResponse(
                        member.getProject().getProjectId(),
                        member.getProject().getProjectTitle(),
                        member.getRole()
                ))
                .toList();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
