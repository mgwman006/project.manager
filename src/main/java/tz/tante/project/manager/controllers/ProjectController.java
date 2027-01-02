package tz.tante.project.manager.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.tante.project.manager.models.dtos.ApiResponse;
import tz.tante.project.manager.models.dtos.requests.projects.ProjectCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.SiteCreateDTO;
import tz.tante.project.manager.models.dtos.responses.ProjectDetailsDTO;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.services.ProjectService;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@AllArgsConstructor
public class ProjectController
{
  private final ProjectService projectService;

  @PostMapping
  public ResponseEntity<ApiResponse<ProjectDetailsDTO>> createProject(@Valid @RequestBody ProjectCreateDTO request)
  {
    ProjectDetailsDTO project = projectService.createProject(request);
    return ResponseEntity.status(HttpStatus.CREATED.value())
      .body(ApiResponse.success(project,HttpStatus.CREATED.value()));
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<ProjectDetailsDTO>>> getAllProjects()
  {
    List<ProjectDetailsDTO> projects = projectService.getAllProjects();
    return ResponseEntity.status(HttpStatus.OK.value())
      .body(ApiResponse.success(projects,HttpStatus.OK.value()));
  }

  @GetMapping("/organizations/{organizationId}")
  public ResponseEntity<ApiResponse<List<ProjectDetailsDTO>>> getProjectsByOrganization(
    @PathVariable Long organizationId)
  {
    return ResponseEntity.ok(ApiResponse.success(projectService.getProjectsByOrganization(organizationId), HttpStatus.OK.value()));
  }

  @PostMapping("/{projectId}/complete")
  public ResponseEntity<ApiResponse<ProjectDetailsDTO>> completeProject(@PathVariable Long projectId)
  {
    return ResponseEntity.ok(ApiResponse.success(projectService.completeProject(projectId), HttpStatus.OK.value()));
  }

  @PostMapping("/{projectId}/sites")
  public ResponseEntity<ApiResponse<SiteDetailsDTO>> addSiteToProject(
    @PathVariable Long projectId,
    @Valid @RequestBody SiteCreateDTO request)
  {
    SiteDetailsDTO site = projectService.addSiteToProject(projectId, request);
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.success(site, HttpStatus.CREATED.value()));
  }

  @GetMapping("/{projectId}/sites")
  public ResponseEntity<ApiResponse<List<SiteDetailsDTO>>> getSitesByProject(@PathVariable Long projectId)
  {
    List<SiteDetailsDTO> sites = projectService.getSitesByProject(projectId);
    return ResponseEntity.ok(ApiResponse.success(sites, HttpStatus.OK.value()));
  }

 }
