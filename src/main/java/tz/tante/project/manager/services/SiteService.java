package tz.tante.project.manager.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.tante.project.manager.enums.SiteStatus;
import tz.tante.project.manager.exceptions.TanteException;
import tz.tante.project.manager.models.dtos.AddressDTO;
import tz.tante.project.manager.models.dtos.requests.sites.LocationCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.SiteCreateDTO;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.models.entities.Address;
import tz.tante.project.manager.models.entities.Location;
import tz.tante.project.manager.models.entities.Site;
import tz.tante.project.manager.repositories.SiteRepository;
import tz.tante.project.manager.utilities.Utils;

@AllArgsConstructor
@Service
public class SiteService
{
  private final SiteRepository siteRepository;

  @Transactional
  public Site createSite(SiteCreateDTO request)
  {
    if (request.propertyId() == null && request.location() == null)
    {
      throw new TanteException("Location is required when propertyId is not provided");
    }

    Site site = new Site();
    site.setName(request.name());
    site.setDescription(request.description());
    site.setPropertyId(request.propertyId());
    site.setSiteStatus(SiteStatus.INPROGRESS);
    site.setCreatedByUserAccountId(request.createdByUserAccountId());

    if (request.location() != null)
    {
      Location location = mapToLocation(request.location());
      location.setCreatedByUserAccountId(request.createdByUserAccountId());
      location.setSite(site);
      site.setLocation(location);
    }

    return siteRepository.save(site);
  }

  private Location mapToLocation(LocationCreateDTO request)
  {
    AddressDTO address = request.address();

    Location location = new Location();
    location.setLatitude(request.latitude());
    location.setLongitude(request.longitude());
    location.setAddress(new Address(
      address.postalCode(),
      address.houseNumber(),
      address.streetName(),
      address.ward(),
      address.district(),
      address.city(),
      address.region(),
      address.country()));
    return location;
  }

  public SiteDetailsDTO getSiteDetails(Long siteId)
  {
    Site site = siteRepository.findById(siteId)
      .orElseThrow(() -> new TanteException("Site not found with ID: " + siteId));
    return Utils.mapToSiteDetailsDTO(site);
  }
}
