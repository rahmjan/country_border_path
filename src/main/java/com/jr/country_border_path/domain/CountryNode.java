package com.jr.country_border_path.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A node in the search graph: one country, identified by its cca3 code. */
@Entity
@Table(name = "country_node")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CountryNode {

  @Id
  @Column(name = "cca3", length = 3, nullable = false)
  private String cca3;

  @Column(name = "name_common")
  private String nameCommon;
}
