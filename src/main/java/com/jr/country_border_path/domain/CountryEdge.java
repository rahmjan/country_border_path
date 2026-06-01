package com.jr.country_border_path.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A directed edge in the search graph. Borders are undirected, so each land border is stored as two
 * edges (one per direction) to keep adjacency lookups a single-column scan.
 */
@Entity
@Table(name = "country_edge")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CountryEdge {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "from_cca3", length = 3, nullable = false)
  private String fromCca3;

  @Column(name = "to_cca3", length = 3, nullable = false)
  private String toCca3;

  public CountryEdge(String fromCca3, String toCca3) {
    this.fromCca3 = fromCca3;
    this.toCca3 = toCca3;
  }
}
