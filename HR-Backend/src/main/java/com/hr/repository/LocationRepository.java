package com.hr.repository;

import com.hr.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface LocationRepository
        extends JpaRepository<Location, BigDecimal> {
}
