package tz.tante.project.manager.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.tante.project.manager.models.entities.TaskActivity;

import java.util.Optional;

public interface TaskActivityRepository extends JpaRepository<TaskActivity, Long>
{
  Optional<TaskActivity> findByIdAndTaskId(Long id, Long taskId);
}
