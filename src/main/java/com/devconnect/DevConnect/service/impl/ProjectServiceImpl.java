package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolutionHelper skillResolutionHelper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper,
            SkillResolutionHelper skillResolutionHelper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        String normalizedSkill = SkillResolutionHelper.requireNonBlank(skill, "skill");
        return projectRepository.findBySkillName(normalizedSkill).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found with id: " + developerId
            );
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        String title = SkillResolutionHelper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = SkillResolutionHelper.requireNonBlank(request.getProjectDescription(), "projectDescription");
        Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "projectOwnerId");

        if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCase(owner.getId(), title)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns a project with title: " + title
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(description);
        project.setProjectOwner(owner);
        project.setGitHubUrl(DeveloperMapper.trimToNull(request.getGitHubUrl()));

        List<Skill> techStack = skillResolutionHelper.resolveSkills(request.getTechStack());
        applyTechStack(project, techStack);
        reconcileMembers(project, request.getMembers());

        Project saved = projectRepository.saveAndFlush(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Project existing = findProjectOrThrow(projectId);

        String title = SkillResolutionHelper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = SkillResolutionHelper.requireNonBlank(request.getProjectDescription(), "projectDescription");
        Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "projectOwnerId");

        if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                owner.getId(), title, projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns another project with title: " + title
            );
        }

        existing.setProjectTitle(title);
        existing.setProjectDescription(description);
        existing.setProjectOwner(owner);
        existing.setGitHubUrl(DeveloperMapper.trimToNull(request.getGitHubUrl()));

        List<Skill> techStack = skillResolutionHelper.resolveSkills(request.getTechStack());
        applyTechStack(existing, techStack);
        reconcileMembers(existing, request.getMembers());

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Project existing = findProjectOrThrow(projectId);

        if (request.isProjectTitleSet()) {
            existing.setProjectTitle(
                    SkillResolutionHelper.requireNonBlank(request.getProjectTitle(), "projectTitle")
            );
        }
        if (request.isProjectDescriptionSet()) {
            existing.setProjectDescription(
                    SkillResolutionHelper.requireNonBlank(request.getProjectDescription(), "projectDescription")
            );
        }
        if (request.isProjectOwnerIdSet()) {
            Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "projectOwnerId");
            existing.setProjectOwner(owner);
        }
        if ((request.isProjectTitleSet() || request.isProjectOwnerIdSet())
                && projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                        existing.getProjectOwner().getId(), existing.getProjectTitle(), projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns another project with title: " + existing.getProjectTitle()
            );
        }
        if (request.isGitHubUrlSet()) {
            existing.setGitHubUrl(DeveloperMapper.trimToNull(request.getGitHubUrl()));
        }
        if (request.isTechStackSet()) {
            List<Skill> techStack = skillResolutionHelper.resolveSkills(request.getTechStack());
            applyTechStack(existing, techStack);
        }
        if (request.isMembersSet()) {
            reconcileMembers(existing, request.getMembers());
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId
                ));
    }

    private Developer resolveDeveloperOrThrow(Long developerId, String fieldName) {
        if (developerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId
                ));
    }

    private void applyTechStack(Project project, List<Skill> techStack) {
        project.setTechStack(new ArrayList<>(techStack));
        project.setSkills(new ArrayList<>(techStack.stream().map(Skill::getName).toList()));
    }

    private void reconcileMembers(Project project, List<ProjectMemberRequest> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        Set<Long> requestedDeveloperIds = new HashSet<>();
        Map<Long, ProjectMemberRequest> desiredByDeveloperId = new HashMap<>();
        for (ProjectMemberRequest req : memberRequests) {
            if (req == null || req.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each member must include developerId");
            }
            if (!requestedDeveloperIds.add(req.getDeveloperId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Duplicate developerId in project members: " + req.getDeveloperId()
                );
            }
            desiredByDeveloperId.put(req.getDeveloperId(), req);
        }

        // Remove members no longer present
        project.getMembers().removeIf(existingMember ->
                !requestedDeveloperIds.contains(existingMember.getDeveloper().getId()));

        // Update existing retained members and track already-present IDs
        Set<Long> retainedIds = new HashSet<>();
        for (ProjectMember existingMember : project.getMembers()) {
            Long devId = existingMember.getDeveloper().getId();
            retainedIds.add(devId);
            ProjectMemberRequest req = desiredByDeveloperId.get(devId);
            existingMember.setRole(req.getRole() != null ? req.getRole() : ProjectMemberRole.MEMBER);
        }

        // Add new members
        for (ProjectMemberRequest req : memberRequests) {
            if (!retainedIds.contains(req.getDeveloperId())) {
                Developer memberDeveloper = resolveDeveloperOrThrow(req.getDeveloperId(), "members[].developerId");
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDeveloper);
                newMember.setRole(req.getRole() != null ? req.getRole() : ProjectMemberRole.MEMBER);
                project.getMembers().add(newMember);
            }
        }
    }
}
