package tz.tante.project.manager.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.util.List;

public record SiteTaskDTO(
  Long id,
  Long siteId,
  String name,
  String description,
  @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate startDate,
  @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate expectedEndDate,
  @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate actualEndDate,
  List<TaskActivityDTO> activities)
{
}
