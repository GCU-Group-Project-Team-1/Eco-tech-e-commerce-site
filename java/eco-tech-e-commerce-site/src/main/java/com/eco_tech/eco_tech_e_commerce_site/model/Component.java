package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;

public class Component {

    private Integer id;

    private PhoneModel model;

    private String name;            // e.g. "Display"

    private String description;

    private Country country;        // where it comes from (can be null)

    private boolean replaceable;

    private BigDecimal cost;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public PhoneModel getModel() { return model; }
    public void setModel(PhoneModel model) { this.model = model; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }

    public boolean isReplaceable() { return replaceable; }
    public void setReplaceable(boolean replaceable) { this.replaceable = replaceable; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
}
