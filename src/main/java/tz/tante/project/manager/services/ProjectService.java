package tz.tante.project.manager.services;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.tante.project.manager.enums.ProjectStatus;
import tz.tante.project.manager.enums.SiteStatus;
import tz.tante.project.manager.exceptions.ResourceNotFoundException;
import tz.tante.project.manager.exceptions.TanteException;
import tz.tante.project.manager.models.dtos.AddressDTO;
import tz.tante.project.manager.models.dtos.requests.projects.ProjectCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.LocationCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.SiteCreateDTO;
import tz.tante.project.manager.models.dtos.responses.ProjectDetailsDTO;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.models.entities.*;
import tz.tante.project.manager.repositories.ProjectRepository;
import tz.tante.project.manager.repositories.SequenceRepository;
import tz.tante.project.manager.utilities.Utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static java.time.ZoneOffset.UTC;

@AllArgsConstructor
@Service
public class ProjectService
{
  private final ProjectRepository projectRepository;
  private final SequenceRepository sequenceRepository;

  @Transactional
  public ProjectDetailsDTO createProject(ProjectCreateDTO request)
  {
    try
    {
      int year = LocalDate.now(UTC).getYear();
      ProjectSequence sequence = sequenceRepository.findForUpdate(request.organizationId(), year)
        .orElseGet(() -> createSequence(year, request.organizationId()));
      long nextSequence = sequence.getLastSequence() + 1;
      sequence.setLastSequence(nextSequence);

      Project project = mapToProject(request, year, nextSequence);

      project = projectRepository.save(project);
      return mapToProjectDetailsDTO(project);
    }
    catch (Exception exception)
    {
      throw new TanteException("Failed to create project: " + exception.getMessage());
    }
  }

  private Project mapToProject(ProjectCreateDTO request, int year, long nextSequence)
  {
    Project project = new Project();
    project.setOrganizationId(request.organizationId());
    project.setCode(generateProjectCode(request.organizationId(), year, nextSequence));
    project.setName(request.name());
    project.setDescription(request.description());
    project.setStatus(ProjectStatus.PLANNING);
    project.setStartDate(request.startDate());
    project.setExpectedEndDate(request.expectedEndDate());
    project.setCreatedByUserAccountId(request.createdByUserAccountId());
    return project;
  }

  private ProjectSequence createSequence(int year, Long organizationId)
  {
    ProjectSequence sequence = new ProjectSequence();
    sequence.setOrganizationId(organizationId);
    sequence.setYear(year);
    sequence.setLastSequence(0L);
    return sequenceRepository.save(sequence);
  }

  private String generateProjectCode(Long organizationId, int year, long sequence)
  {
    return String.format("PRJ-%d-%d-%04d", organizationId, year, sequence);
  }

  private ProjectDetailsDTO mapToProjectDetailsDTO(Project project)
  {
    return new ProjectDetailsDTO(
      project.getId(),
      project.getOrganizationId(),
      project.getName(),
      project.getDescription(),
      project.getCode(),
      project.getStatus(),
      project.getStartDate(),
      project.getExpectedEndDate(),
      project.getActualEndDate()
    );
  }

  public List<ProjectDetailsDTO> getAllProjects()
  {
    List<Project> projects = projectRepository.findAll();
    return projects.stream()
      .map(this::mapToProjectDetailsDTO)
      .toList();
  }

  public List<ProjectDetailsDTO> getProjectsByOrganization(Long organizationId)
  {
    if (organizationId <= 0)
    {
      throw new TanteException("Invalid organization ID: " + organizationId);
    }
    return projectRepository.findByOrganizationId(organizationId).stream()
      .map(this::mapToProjectDetailsDTO)
      .toList();
  }

  @Transactional
  public ProjectDetailsDTO completeProject(Long projectId)
  {
    Project project = projectRepository.findForUpdate(projectId)
      .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
    if (project.getStatus() != ProjectStatus.COMPLETED)
    {
      project.setStatus(ProjectStatus.COMPLETED);
      project.setActualEndDate(LocalDateTime.now(UTC).truncatedTo(ChronoUnit.MICROS));
    }
    return mapToProjectDetailsDTO(project);
  }

  @Transactional
  public SiteDetailsDTO addSiteToProject(Long projectId, @Valid SiteCreateDTO request)
  {
    Project project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

    Site site = mapToSite(request);
    site.setProject(project);
    project.addSite(site);

    projectRepository.save(project);

    return Utils.mapToSiteDetailsDTO(site);
  }

  public Site mapToSite(SiteCreateDTO request)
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

    return site;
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

  public List<SiteDetailsDTO> getSitesByProject(Long projectId)
  {
    Project project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

    return project.getSites().stream()
      .map(Utils::mapToSiteDetailsDTO)
      .toList();
  }
}
