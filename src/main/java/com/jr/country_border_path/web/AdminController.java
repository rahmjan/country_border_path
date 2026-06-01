package com.jr.country_border_path.web;

import com.jr.country_border_path.service.CountryGraphService;
import com.jr.country_border_path.service.CountryImportService;
import com.jr.country_border_path.web.dto.GraphBuildResult;
import com.jr.country_border_path.web.dto.ImportResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Admin endpoints to populate and (re)build the search graph. */
@RestController
@RequiredArgsConstructor
public class AdminController {

  private final CountryImportService importService;
  private final CountryGraphService graphService;

  /** Downloads the latest countries dataset into the raw {@code country} table. */
  @PostMapping("/countries/import")
  public ImportResult importCountries() {
    return importService.importCountries();
  }

  /** Transforms the raw data into the search graph and atomically replaces the live tables. */
  @PostMapping("/countries/graph/rebuild")
  public GraphBuildResult rebuildGraph() {
    return graphService.rebuild();
  }
}
