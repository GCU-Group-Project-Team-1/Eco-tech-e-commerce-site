package com.eco_tech.eco_tech_e_commerce_site.model;

public class Country {

    private Integer id;

    private String name;

    private Integer distToUk;       // km

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getDistToUk() { return distToUk; }
    public void setDistToUk(Integer distToUk) { this.distToUk = distToUk; }
}
