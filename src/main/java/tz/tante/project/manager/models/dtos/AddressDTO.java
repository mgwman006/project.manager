package tz.tante.project.manager.models.dtos;

public record AddressDTO(
  Long postalCode,
  Long houseNumber,
  String streetName,
  String ward,
  String district,
  String city,
  String region,
  String country)
{
}
