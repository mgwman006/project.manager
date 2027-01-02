package tz.tante.project.manager.models.dtos.requests.sites;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import tz.tante.project.manager.models.dtos.AddressDTO;

public record LocationCreateDTO(
  String name,
  @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
  @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
  Double latitude,
  @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
  @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
  Double longitude,
  @Valid
  @NotNull(message = "Address is required")
  AddressDTO address)
{
}
