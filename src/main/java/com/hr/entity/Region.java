package com.hr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "regions")
@Getter
@Setter
@NoArgsConstructor
public class Region {

    @Id
    @Column(name = "region_id", precision = 10, scale = 0)
    private BigDecimal regionId;

    @Column(name = "region_name", length = 25)
    private String regionName;
}
