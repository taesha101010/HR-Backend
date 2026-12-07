package com.hr.repository;

import com.hr.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface LocationRepository
        extends JpaRepository<Location, BigDecimal> {
    List<Location> findByCountry_Region_RegionId(BigDecimal regionId);
}
