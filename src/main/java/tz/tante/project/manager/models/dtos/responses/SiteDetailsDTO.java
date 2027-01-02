package tz.tante.project.manager.models.dtos.responses;

import tz.tante.project.manager.enums.SiteStatus;

public record SiteDetailsDTO(
  Long id,
  Long projectId,
  String name,
  String description,
  Long propertyId,
  SiteStatus siteStatus,
  LocationDetailsDTO location,
  Long createdByUserAccountId)
{
}
