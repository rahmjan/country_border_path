package com.jr.country_border_path.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;

/**
 * Stores a list of cca3 codes as a single comma-separated column. cca3 codes are 3-letter ASCII, so
 * a comma separator is unambiguous and avoids needing a JSON/array column type.
 */
@Converter
public class StringListConverter implements AttributeConverter<List<String>, String> {

  @Override
  public String convertToDatabaseColumn(List<String> attribute) {
    return (attribute == null || attribute.isEmpty()) ? "" : String.join(",", attribute);
  }

  @Override
  public List<String> convertToEntityAttribute(String dbData) {
    return (dbData == null || dbData.isBlank()) ? List.of() : Arrays.asList(dbData.split(","));
  }
}
