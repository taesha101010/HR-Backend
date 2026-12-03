package com.hr.repository;

import com.hr.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface RegionRepository extends JpaRepository<Region, BigDecimal> {
}