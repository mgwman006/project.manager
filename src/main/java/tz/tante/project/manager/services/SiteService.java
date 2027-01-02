package tz.tante.project.manager.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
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

  public SiteDetailsDTO getSiteDetails(Long siteId)
  {
    Site site = siteRepository.findById(siteId)
      .orElseThrow(() -> new TanteException("Site not found with ID: " + siteId));
    return Utils.mapToSiteDetailsDTO(site);
  }
}
