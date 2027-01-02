package tz.tante.project.manager.models.dtos.requests.sites;

import jakarta.validation.constraints.NotNull;
import tz.tante.project.manager.models.dtos.AddressDTO;

public record LocationCreateDTO(
  String name,
  double latitude,
  double longitude,
  @NotNull(message = "Address is required")
  AddressDTO address)
{
}
