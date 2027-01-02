package tz.tante.project.manager.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record TaskActivityDTO(
  Long id,
  Long taskId,
  String name,
  String description,
  @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate startDate,
  @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate expectedEndDate,
  @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate actualEndDate)
{
}
