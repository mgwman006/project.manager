package tz.tante.project.manager.services;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.tante.project.manager.enums.ProjectStatus;
import tz.tante.project.manager.exceptions.ResourceNotFoundException;
import tz.tante.project.manager.exceptions.TanteException;
import tz.tante.project.manager.models.dtos.requests.projects.ProjectCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.SiteCreateDTO;
import tz.tante.project.manager.models.dtos.responses.ProjectDetailsDTO;
import tz.tante.project.manager.models.dtos.responses.SiteDetailsDTO;
import tz.tante.project.manager.models.entities.Project;
import tz.tante.project.manager.models.entities.ProjectSequence;
import tz.tante.project.manager.models.entities.Site;
import tz.tante.project.manager.repositories.ProjectRepository;
import tz.tante.project.manager.repositories.SequenceRepository;
import tz.tante.project.manager.utilities.Utils;

import java.time.LocalDate;
import java.util.List;

import static java.time.ZoneOffset.UTC;

@AllArgsConstructor
@Service
public class ProjectService
{
  private final ProjectRepository projectRepository;
  private final SequenceRepository sequenceRepository;
  private final SiteService siteService;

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

      Project project = new Project();
      project.setOrganizationId(request.organizationId());
      project.setCode(generateProjectCode(request.organizationId(), year, nextSequence));
      project.setName(request.name());
      project.setDescription(request.description());
      project.setStatus(ProjectStatus.PLANNING);
      project.setStartDate(request.startDate());
      project.setExpectedEndDate(request.expectedEndDate());
      project.setCreatedByUserAccountId(request.createdByUserAccountId());

      project = projectRepository.save(project);
      return mapToProjectDetailsDTO(project);
    }
    catch (Exception exception)
    {
      throw new TanteException("Failed to create project: " + exception.getMessage());
    }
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
  public SiteDetailsDTO addSiteToProject(Long projectId, @Valid SiteCreateDTO request)
  {
    Project project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

    Site site = siteService.createSite(request);
    site.setProject(project);
    project.addSite(site);

    projectRepository.save(project);

    return Utils.mapToSiteDetailsDTO(site);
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
