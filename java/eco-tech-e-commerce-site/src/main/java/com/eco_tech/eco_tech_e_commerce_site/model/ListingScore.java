package com.eco_tech.eco_tech_e_commerce_site.model;

import java.time.LocalDateTime;

/**
 * Read-only. The database creates this row itself (trigger on insert into phone_listing)
 * and calculates total_pts, so Java must never save or change it.
 */
public class ListingScore {

    private Integer listingId;

    private Integer distanceKm;     // assembly country to UK

    private Integer totalPts;       // the sustainability score

    private LocalDateTime scoredAt;

    public Integer getListingId() { return listingId; }
    public void setListingId(Integer listingId) { this.listingId = listingId; }

    public Integer getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Integer distanceKm) { this.distanceKm = distanceKm; }

    public Integer getTotalPts() { return totalPts; }
    public void setTotalPts(Integer totalPts) { this.totalPts = totalPts; }

    public LocalDateTime getScoredAt() { return scoredAt; }
    public void setScoredAt(LocalDateTime scoredAt) { this.scoredAt = scoredAt; }
}
