package tz.tante.project.manager.models.dtos.requests.sites;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskActivityCreateDTO(
  @NotBlank(message = "Name is required")
  @Size(max = 255, message = "Name must be at most 255 characters")
  String name,
  @Size(max = 2000, message = "Description must be at most 2000 characters")
  String description,
  @NotNull(message = "Start date is required")
  LocalDate startDate,
  @NotNull(message = "Expected end date is required")
  LocalDate expectedEndDate)
{
}
