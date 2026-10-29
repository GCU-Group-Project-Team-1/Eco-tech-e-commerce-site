package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;

public class ConditionGrade {

    private Integer id;

    private String name;            // e.g. "Excellent"

    private BigDecimal points;      // the condition score

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPoints() { return points; }
    public void setPoints(BigDecimal points) { this.points = points; }
}
