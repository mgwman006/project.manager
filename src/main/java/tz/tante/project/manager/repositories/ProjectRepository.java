package tz.tante.project.manager.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.tante.project.manager.models.entities.Project;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long>
{
  List<Project> findByOrganizationId(Long organizationId);
}
