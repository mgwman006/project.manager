package tz.tante.project.manager.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.tante.project.manager.models.dtos.ApiResponse;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.services.SiteService;

@RestController
@RequestMapping("/api/sites")
@AllArgsConstructor
public class SiteController
{
  private final SiteService siteService;

  @GetMapping("/{siteId}")
  public ResponseEntity<ApiResponse<SiteDetailsDTO>> getSiteDetails(@PathVariable Long siteId)
  {
    SiteDetailsDTO siteDetails = siteService.getSiteDetails(siteId);
    return ResponseEntity.ok(ApiResponse.success(siteDetails, 200));
  }
}
