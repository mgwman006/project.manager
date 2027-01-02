package tz.tante.project.manager.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.tante.project.manager.exceptions.ResourceNotFoundException;
import tz.tante.project.manager.exceptions.TanteException;
import tz.tante.project.manager.models.dtos.requests.sites.SiteTaskCreateDTO;
import tz.tante.project.manager.models.dtos.requests.sites.TaskActivityCreateDTO;
import tz.tante.project.manager.models.dtos.responses.SiteTaskDTO;
import tz.tante.project.manager.models.dtos.responses.TaskActivityDTO;
import tz.tante.project.manager.models.entities.Site;
import tz.tante.project.manager.models.entities.SiteTask;
import tz.tante.project.manager.models.entities.TaskActivity;
import tz.tante.project.manager.repositories.SiteRepository;
import tz.tante.project.manager.repositories.SiteTaskRepository;
import tz.tante.project.manager.repositories.TaskActivityRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static java.time.ZoneOffset.UTC;

@Service
@AllArgsConstructor
public class SitePlanningService
{
  private final SiteRepository siteRepository;
  private final SiteTaskRepository taskRepository;
  private final TaskActivityRepository activityRepository;

  @Transactional(readOnly = true)
  public List<SiteTaskDTO> getTasks(Long siteId)
  {
    if (!siteRepository.existsById(siteId))
    {
      throw new ResourceNotFoundException("Site not found: " + siteId);
    }
    return taskRepository.findBySiteIdOrderByStartDateAscIdAsc(siteId).stream()
      .map(this::mapTask)
      .toList();
  }

  @Transactional
  public SiteTaskDTO createTask(Long siteId, SiteTaskCreateDTO request)
  {
    validateDates(request.startDate(), request.expectedEndDate());
    Site site = siteRepository.findById(siteId)
      .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + siteId));
    SiteTask task = new SiteTask();
    task.setSite(site);
    task.setName(request.name().trim());
    task.setDescription(request.description() == null ? null : request.description().trim());
    task.setStartDate(request.startDate());
    task.setExpectedEndDate(request.expectedEndDate());
    return mapTask(taskRepository.save(task));
  }

  @Transactional
  public TaskActivityDTO createActivity(Long siteId, Long taskId, TaskActivityCreateDTO request)
  {
    validateDates(request.startDate(), request.expectedEndDate());
    SiteTask task = findTaskForUpdate(siteId, taskId);
    if (task.getActualEndDate() != null)
    {
      throw new TanteException("Cannot add activities to a completed task.");
    }
    if (request.startDate().isBefore(task.getStartDate()) || request.expectedEndDate().isAfter(task.getExpectedEndDate()))
    {
      throw new TanteException("Activity dates must be within the task's dates.");
    }
    TaskActivity activity = new TaskActivity();
    activity.setTask(task);
    activity.setName(request.name().trim());
    activity.setDescription(request.description() == null ? null : request.description().trim());
    activity.setStartDate(request.startDate());
    activity.setExpectedEndDate(request.expectedEndDate());
    task.getActivities().add(activity);
    return mapActivity(activityRepository.save(activity));
  }

  @Transactional
  public SiteTaskDTO completeTask(Long siteId, Long taskId)
  {
    SiteTask task = findTaskForUpdate(siteId, taskId);
    if (task.getActualEndDate() == null)
    {
      if (task.getActivities().stream().anyMatch(activity -> activity.getActualEndDate() == null))
      {
        throw new TanteException("Complete all activities before completing the task.");
      }
      task.setActualEndDate(LocalDate.now(UTC));
    }
    return mapTask(task);
  }

  @Transactional
  public TaskActivityDTO completeActivity(Long siteId, Long taskId, Long activityId)
  {
    SiteTask task = findTaskForUpdate(siteId, taskId);
    TaskActivity activity = activityRepository.findByIdAndTaskId(activityId, task.getId())
      .orElseThrow(() -> new ResourceNotFoundException("Activity not found for task: " + activityId));
    if (activity.getActualEndDate() == null)
    {
      if (task.getActualEndDate() != null)
      {
        throw new TanteException("Cannot change activities on a completed task.");
      }
      activity.setActualEndDate(LocalDate.now(UTC));
    }
    return mapActivity(activity);
  }

  private SiteTask findTaskForUpdate(Long siteId, Long taskId)
  {
    return taskRepository.findForUpdate(taskId, siteId)
      .orElseThrow(() -> new ResourceNotFoundException("Task not found for site: " + taskId));
  }

  private void validateDates(LocalDate startDate, LocalDate expectedEndDate)
  {
    if (startDate.isAfter(expectedEndDate))
    {
      throw new TanteException("Expected end date must be on or after the start date.");
    }
  }

  private SiteTaskDTO mapTask(SiteTask task)
  {
    List<TaskActivityDTO> activities = task.getActivities().stream()
      .sorted(Comparator.comparing(TaskActivity::getStartDate).thenComparing(TaskActivity::getId))
      .map(this::mapActivity)
      .toList();
    return new SiteTaskDTO(task.getId(), task.getSite().getId(), task.getName(),
      task.getDescription(), task.getStartDate(), task.getExpectedEndDate(), task.getActualEndDate(), activities);
  }

  private TaskActivityDTO mapActivity(TaskActivity activity)
  {
    return new TaskActivityDTO(activity.getId(), activity.getTask().getId(), activity.getName(),
      activity.getDescription(), activity.getStartDate(), activity.getExpectedEndDate(), activity.getActualEndDate());
  }
}
