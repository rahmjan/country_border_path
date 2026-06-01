package com.jr.country_border_path.repo;

import com.jr.country_border_path.domain.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, String> {}
