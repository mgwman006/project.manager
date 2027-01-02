package tz.tante.project.manager.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.tante.project.manager.models.dtos.ApiResponse;
import tz.tante.project.manager.models.dtos.requests.sites.SiteTaskCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.TaskActivityCreateDTO;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.models.dtos.responses.SiteTaskDTO;
import tz.tante.project.manager.models.dtos.responses.TaskActivityDTO;
import tz.tante.project.manager.services.SitePlanningService;
import tz.tante.project.manager.services.SiteService;

import java.util.List;

@RestController
@RequestMapping("/api/sites")
@AllArgsConstructor
public class SiteController
{
  private final SiteService siteService;
  private final SitePlanningService sitePlanningService;

  @GetMapping("/{siteId}")
  public ResponseEntity<ApiResponse<SiteDetailsDTO>> getSiteDetails(@PathVariable Long siteId)
  {
    SiteDetailsDTO siteDetails = siteService.getSiteDetails(siteId);
    return ResponseEntity.ok(ApiResponse.success(siteDetails, 200));
  }

  @GetMapping("/{siteId}/tasks")
  public ResponseEntity<ApiResponse<List<SiteTaskDTO>>> getTasks(@PathVariable Long siteId)
  {
    return ResponseEntity.ok(ApiResponse.success(sitePlanningService.getTasks(siteId), HttpStatus.OK.value()));
  }

  @PostMapping("/{siteId}/tasks")
  public ResponseEntity<ApiResponse<SiteTaskDTO>> createTask(@PathVariable Long siteId, @Valid @RequestBody SiteTaskCreateDTO request)
  {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.success(sitePlanningService.createTask(siteId, request), HttpStatus.CREATED.value()));
  }

  @PostMapping("/{siteId}/tasks/{taskId}/activities")
  public ResponseEntity<ApiResponse<TaskActivityDTO>> createActivity(
    @PathVariable Long siteId, @PathVariable Long taskId, @Valid @RequestBody TaskActivityCreateDTO request)
  {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.success(sitePlanningService.createActivity(siteId, taskId, request), HttpStatus.CREATED.value()));
  }

  @PostMapping("/{siteId}/tasks/{taskId}/complete")
  public ResponseEntity<ApiResponse<SiteTaskDTO>> completeTask(@PathVariable Long siteId, @PathVariable Long taskId)
  {
    return ResponseEntity.ok(ApiResponse.success(sitePlanningService.completeTask(siteId, taskId), HttpStatus.OK.value()));
  }

  @PostMapping("/{siteId}/tasks/{taskId}/activities/{activityId}/complete")
  public ResponseEntity<ApiResponse<TaskActivityDTO>> completeActivity(
    @PathVariable Long siteId, @PathVariable Long taskId, @PathVariable Long activityId)
  {
    return ResponseEntity.ok(ApiResponse.success(sitePlanningService.completeActivity(siteId, taskId, activityId), HttpStatus.OK.value()));
  }
}
