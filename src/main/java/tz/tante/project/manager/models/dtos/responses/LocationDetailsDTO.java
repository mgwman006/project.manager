package tz.tante.project.manager.models.dtos.responses;

import tz.tante.project.manager.models.dtos.AddressDTO;

public record LocationDetailsDTO(
  Double latitude,
  Double longitude,
  AddressDTO address)
{
}
