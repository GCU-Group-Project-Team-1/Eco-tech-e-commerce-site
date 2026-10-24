package com.eco_tech.eco_tech_e_commerce_site.model;

import java.time.LocalDateTime;

public class User {

    // Lower-case constants on purpose: they must match the database enum values exactly.
    public enum AccountType { personal, business }

    private Integer id;

    private String email;

    private String displayName;

    private String passwordHash;

    private AccountType accountType;

    private boolean admin;

    private LocalDateTime joinedAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
}
