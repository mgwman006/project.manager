package tz.tante.project.manager.utilities;

import tz.tante.project.manager.models.dtos.AddressDTO;
import tz.tante.project.manager.models.dtos.responses.LocationDetailsDTO;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.models.entities.Address;
import tz.tante.project.manager.models.entities.Location;
import tz.tante.project.manager.models.entities.Site;

public class Utils
{
  public static String normalizePhone(String phone)
  {
    phone = phone.trim().replaceAll("\\s+", "");

    if (phone.startsWith("0"))
    {
      return "+255" + phone.substring(1);
    }

    if (phone.startsWith("255"))
    {
      return "+" + phone;
    }

    if (phone.startsWith("+255")) {
      return phone;
    }

    throw new IllegalArgumentException("Invalid phone number");
  }

  public static SiteDetailsDTO mapToSiteDetailsDTO(Site site)
  {
    return new SiteDetailsDTO(
      site.getId(),
      site.getProject().getId(),
      site.getName(),
      site.getDescription(),
      site.getPropertyId(),
      site.getSiteStatus(),
      mapToLocationDetailsDTO(site.getLocation()),
      site.getCreatedByUserAccountId());
  }

  public static LocationDetailsDTO mapToLocationDetailsDTO(Location location)
  {
    if (location == null)
    {
      return null;
    }

    Address address = location.getAddress();
    AddressDTO addressDTO = address == null ? null : new AddressDTO(
      address.getPostalCode(),
      address.getHouseNumber(),
      address.getStreetName(),
      address.getWard(),
      address.getDistrict(),
      address.getCity(),
      address.getRegion(),
      address.getCountry());

    return new LocationDetailsDTO(location.getLatitude(), location.getLongitude(), addressDTO);
  }
}
