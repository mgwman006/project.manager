package tz.tante.project.manager.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.tante.project.manager.models.entities.Site;

public interface SiteRepository extends JpaRepository<Site, Long>
{
}
