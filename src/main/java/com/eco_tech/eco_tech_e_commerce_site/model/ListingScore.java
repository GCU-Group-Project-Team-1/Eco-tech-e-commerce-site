package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;

// the db works these out, we only read them
public class ListingScore {

    private Integer listingId;
    private Integer batteryPts;
    private BigDecimal conditionPts;
    private Integer packagingPts;
    private Integer chargerPts;
    private Integer totalPts;       // the sustainability score

    public Integer getListingId() { return listingId; }
    public void setListingId(Integer listingId) { this.listingId = listingId; }

    public Integer getBatteryPts() { return batteryPts; }
    public void setBatteryPts(Integer batteryPts) { this.batteryPts = batteryPts; }

    public BigDecimal getConditionPts() { return conditionPts; }
    public void setConditionPts(BigDecimal conditionPts) { this.conditionPts = conditionPts; }

    public Integer getPackagingPts() { return packagingPts; }
    public void setPackagingPts(Integer packagingPts) { this.packagingPts = packagingPts; }

    public Integer getChargerPts() { return chargerPts; }
    public void setChargerPts(Integer chargerPts) { this.chargerPts = chargerPts; }

    public Integer getTotalPts() { return totalPts; }
    public void setTotalPts(Integer totalPts) { this.totalPts = totalPts; }
}
