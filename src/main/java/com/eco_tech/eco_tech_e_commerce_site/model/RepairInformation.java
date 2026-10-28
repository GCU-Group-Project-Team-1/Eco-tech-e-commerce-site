package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;

public class RepairInformation {

    private Integer id;

    private PhoneModel model;

    private Integer duration;

    private String repairType;

    private String description;

    private BigDecimal cost;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public PhoneModel getModel() { return model; }
    public void setModel(PhoneModel model) { this.model = model; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public String getRepairType() { return repairType; }
    public void setRepairType(String repairType) { this.repairType = repairType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
}
