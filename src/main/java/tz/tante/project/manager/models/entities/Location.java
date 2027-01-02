package tz.tante.project.manager.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "site_locations")
public class Location extends BaseEntity
{
  @Column
  private Double latitude;

  @Column
  private Double longitude;

  @Embedded
  private Address address;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "site_id", nullable = false, unique = true)
  private Site site;
}
