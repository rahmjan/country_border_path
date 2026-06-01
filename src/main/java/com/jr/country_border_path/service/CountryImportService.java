package com.jr.country_border_path.service;

import com.jr.country_border_path.config.AppProperties;
import com.jr.country_border_path.domain.Country;
import com.jr.country_border_path.exception.CountriesImportException;
import com.jr.country_border_path.repo.CountryRepository;
import com.jr.country_border_path.web.dto.CountryJson;
import com.jr.country_border_path.web.dto.ImportResult;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** Downloads the countries dataset and replaces the raw {@code country} table with it. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CountryImportService {

  private final RestClient countriesRestClient;
  private final CountryRepository countryRepository;
  private final ObjectMapper objectMapper;
  private final AppProperties properties;

  @Transactional
  public ImportResult importCountries() {
    String dataUrl = properties.countries().dataUrl();
    List<CountryJson> downloaded = download(dataUrl);
    Instant now = Instant.now();

    List<Country> countries =
        downloaded.stream()
            .filter(c -> c.cca3() != null && !c.cca3().isBlank())
            .map(c -> toEntity(c, now))
            .toList();

    // Replace the table contents so re-running the import is idempotent.
    countryRepository.deleteAllInBatch();
    countryRepository.saveAll(countries);

    log.info("Imported {} countries from {}", countries.size(), dataUrl);
    return new ImportResult(countries.size(), now);
  }

  private List<CountryJson> download(String dataUrl) {
    String payload;
    try {
      // The dataset is served as text/plain, so fetch the raw body and parse it ourselves
      // instead of relying on content-type-based message conversion.
      payload = countriesRestClient.get().uri(dataUrl).retrieve().body(String.class);
    } catch (RestClientException e) {
      throw new CountriesImportException("Failed to download countries dataset: " + dataUrl, e);
    }

    if (payload == null || payload.isBlank()) {
      throw new CountriesImportException("Countries dataset was empty: " + dataUrl, null);
    }

    try {
      return objectMapper.readValue(payload, new TypeReference<List<CountryJson>>() {});
    } catch (Exception e) {
      throw new CountriesImportException("Failed to parse countries dataset: " + dataUrl, e);
    }
  }

  private static Country toEntity(CountryJson c, Instant importedAt) {
    return new Country(
        c.cca3(),
        c.commonName(),
        c.region(),
        c.subregion(),
        c.independent(),
        c.bordersOrEmpty(),
        c.area(),
        importedAt);
  }
}
