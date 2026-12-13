package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setProjectOwner(developerMapper.toSummary(project.getProjectOwner()));
        response.setTechStack(developerMapper.toSkillSummaries(project.getTechStack()));
        response.setMembers(toMemberResponses(project.getMembers()));
        return response;
    }

    private List<ProjectMemberResponse> toMemberResponses(List<ProjectMember> members) {
        if (members == null) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(member -> new ProjectMemberResponse(
                        member.getId(),
                        member.getDeveloper().getId(),
                        member.getDeveloper().getName(),
                        member.getDeveloper().getEmail(),
                        member.getRole(),
                        member.getJoinedAt()
                ))
                .toList();
    }
}
