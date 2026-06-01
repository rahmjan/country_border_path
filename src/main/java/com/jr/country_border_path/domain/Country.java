package com.jr.country_border_path.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Raw country data as downloaded from the source dataset. The import target table. */
@Entity
@Table(name = "country")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Country {

  @Id
  @Column(name = "cca3", length = 3, nullable = false)
  private String cca3;

  @Column(name = "name_common")
  private String nameCommon;

  @Column(name = "region")
  private String region;

  @Column(name = "subregion")
  private String subregion;

  @Column(name = "independent")
  private Boolean independent;

  @Column(name = "borders")
  @Convert(converter = StringListConverter.class)
  private List<String> borders;

  @Column(name = "area")
  private Double area;

  @Column(name = "imported_at")
  private Instant importedAt;
}
