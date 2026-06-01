package com.jr.country_border_path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jr.country_border_path.domain.Country;
import com.jr.country_border_path.repo.CountryRepository;
import com.jr.country_border_path.service.CountryGraphService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * End-to-end test over a real PostgreSQL: seed countries, rebuild the graph (which swaps the live
 * tables), then verify routing works. Requires Docker to be running.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class GraphRebuildIntegrationTest {

  @Container static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.5-alpine");

  @DynamicPropertySource
  static void datasource(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired private CountryRepository countryRepository;
  @Autowired private CountryGraphService graphService;
  @Autowired private MockMvc mockMvc;

  @BeforeEach
  void seed() {
    Instant now = Instant.now();
    countryRepository.deleteAllInBatch();
    countryRepository.saveAll(
        List.of(
            country("CZE", List.of("AUT", "DEU"), now),
            country("AUT", List.of("CZE", "ITA"), now),
            country("ITA", List.of("AUT"), now),
            country("DEU", List.of("CZE"), now),
            country("AUS", List.of(), now)));
    graphService.rebuild();
  }

  @Test
  void routesAcrossBorders() throws Exception {
    mockMvc
        .perform(get("/routing/CZE/ITA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.route[0]").value("CZE"))
        .andExpect(jsonPath("$.route[1]").value("AUT"))
        .andExpect(jsonPath("$.route[2]").value("ITA"));
  }

  @Test
  void noLandRouteReturns400() throws Exception {
    mockMvc.perform(get("/routing/CZE/AUS")).andExpect(status().isBadRequest());
  }

  @Test
  void unknownCountryReturns400() throws Exception {
    mockMvc.perform(get("/routing/CZE/XXX")).andExpect(status().isBadRequest());
  }

  private static Country country(String cca3, List<String> borders, Instant now) {
    return new Country(cca3, cca3 + " name", "Europe", "Test", true, borders, 1.0, now);
  }
}
