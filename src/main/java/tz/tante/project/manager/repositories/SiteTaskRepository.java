package tz.tante.project.manager.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.tante.project.manager.models.entities.SiteTask;

import java.util.List;
import java.util.Optional;

public interface SiteTaskRepository extends JpaRepository<SiteTask, Long>
{
  @EntityGraph(attributePaths = "activities")
  List<SiteTask> findBySiteIdOrderByStartDateAscIdAsc(Long siteId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select task from SiteTask task where task.id = :id and task.site.id = :siteId")
  Optional<SiteTask> findForUpdate(@Param("id") Long id, @Param("siteId") Long siteId);
}
