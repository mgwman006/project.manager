package tz.tante.project.manager.models.dtos;

import jakarta.validation.constraints.NotBlank;

public record AddressDTO(
  Long postalCode,
  Long houseNumber,
  @NotBlank(message = "Street name is required") String streetName,
  @NotBlank(message = "Ward is required") String ward,
  @NotBlank(message = "District is required") String district,
  String city,
  @NotBlank(message = "Region is required") String region,
  @NotBlank(message = "Country is required") String country)
{
}
