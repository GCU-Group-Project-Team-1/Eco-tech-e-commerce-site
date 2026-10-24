package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PhoneModel {

    private Integer id;

    private String brand;

    private String modelName;

    private LocalDate releaseDate;

    private LocalDate supportEndDate;

    private BigDecimal repairable;

    private BigDecimal energyConsumption;

    private Country assemblyCountry;

    private List<Component> components;

    private List<RepairInformation> repairs;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public LocalDate getSupportEndDate() { return supportEndDate; }
    public void setSupportEndDate(LocalDate supportEndDate) { this.supportEndDate = supportEndDate; }

    public BigDecimal getRepairable() { return repairable; }
    public void setRepairable(BigDecimal repairable) { this.repairable = repairable; }

    public BigDecimal getEnergyConsumption() { return energyConsumption; }
    public void setEnergyConsumption(BigDecimal energyConsumption) { this.energyConsumption = energyConsumption; }

    public Country getAssemblyCountry() { return assemblyCountry; }
    public void setAssemblyCountry(Country assemblyCountry) { this.assemblyCountry = assemblyCountry; }

    public List<Component> getComponents() { return components; }
    public void setComponents(List<Component> components) { this.components = components; }

    public List<RepairInformation> getRepairs() { return repairs; }
    public void setRepairs(List<RepairInformation> repairs) { this.repairs = repairs; }
}
