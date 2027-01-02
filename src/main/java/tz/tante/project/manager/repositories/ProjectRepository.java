package tz.tante.project.manager.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.tante.project.manager.models.entities.Project;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long>
{
  List<Project> findByOrganizationId(Long organizationId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select project from Project project where project.id = :id")
  Optional<Project> findForUpdate(@Param("id") Long id);
}
