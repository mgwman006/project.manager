package tz.tante.project.manager.models.dtos.requests.sites;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SiteCreateDTO(
  @NotBlank(message = "Name is required")
  String name,
  String description,
  Long propertyId,
  @Valid
  LocationCreateDTO location,
  @NotNull(message = "Created by user account ID is required")
  Long createdByUserAccountId)
{
}
