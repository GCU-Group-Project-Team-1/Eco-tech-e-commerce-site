package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Listing {

    // lowercase so they match the values in the db
    public enum Status { draft, active, sold, withdrawn }

    private Integer id;

    private User seller;

    private PhoneModel model;

    private ConditionGrade grade;

    private BigDecimal price;

    private String colour;

    private Integer storageGb;

    private Integer ramGb;

    // true when the seller typed the phone in themselves (it isn't in phone_model),
    // so it has no specs and the photo is a stock placeholder
    private boolean customPhone;

    private String imei;

    private Integer batteryHealthPct;

    private boolean imeiCheckPassed;

    private boolean accountLockRemoved;

    private boolean factoryReset;

    private boolean hasOriginalBox;

    private boolean hasCharger;

    private boolean plasticFreePackaging;

    private Status status = Status.draft;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // filled in from listing_scores
    private ListingScore score;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }

    public PhoneModel getModel() { return model; }
    public void setModel(PhoneModel model) { this.model = model; }

    public ConditionGrade getGrade() { return grade; }
    public void setGrade(ConditionGrade grade) { this.grade = grade; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getColour() { return colour; }
    public void setColour(String colour) { this.colour = colour; }

    public Integer getStorageGb() { return storageGb; }
    public void setStorageGb(Integer storageGb) { this.storageGb = storageGb; }

    public String getImei() { return imei; }
    public void setImei(String imei) { this.imei = imei; }

    public Integer getBatteryHealthPct() { return batteryHealthPct; }
    public void setBatteryHealthPct(Integer batteryHealthPct) { this.batteryHealthPct = batteryHealthPct; }

    public boolean isImeiCheckPassed() { return imeiCheckPassed; }
    public void setImeiCheckPassed(boolean imeiCheckPassed) { this.imeiCheckPassed = imeiCheckPassed; }

    public boolean isAccountLockRemoved() { return accountLockRemoved; }
    public void setAccountLockRemoved(boolean accountLockRemoved) { this.accountLockRemoved = accountLockRemoved; }

    public boolean isFactoryReset() { return factoryReset; }
    public void setFactoryReset(boolean factoryReset) { this.factoryReset = factoryReset; }

    public boolean isHasOriginalBox() { return hasOriginalBox; }
    public void setHasOriginalBox(boolean hasOriginalBox) { this.hasOriginalBox = hasOriginalBox; }

    public boolean isHasCharger() { return hasCharger; }
    public void setHasCharger(boolean hasCharger) { this.hasCharger = hasCharger; }

    public boolean isPlasticFreePackaging() { return plasticFreePackaging; }
    public void setPlasticFreePackaging(boolean plasticFreePackaging) { this.plasticFreePackaging = plasticFreePackaging; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public ListingScore getScore() { return score; }
    public void setScore(ListingScore score) { this.score = score; }

    public Integer getRamGb() { return ramGb; }
    public void setRamGb(Integer ramGb) { this.ramGb = ramGb; }

    public boolean isCustomPhone() { return customPhone; }
    public void setCustomPhone(boolean customPhone) { this.customPhone = customPhone; }
}
