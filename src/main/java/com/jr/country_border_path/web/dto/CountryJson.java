package com.jr.country_border_path.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** Subset of a country entry from the mledoze countries dataset that we care about. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CountryJson(
    String cca3,
    Name name,
    String region,
    String subregion,
    Boolean independent,
    Double area,
    List<String> borders) {

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Name(String common, String official) {}

  public String commonName() {
    return name == null ? null : name.common();
  }

  public List<String> bordersOrEmpty() {
    return borders == null ? List.of() : borders;
  }
}
