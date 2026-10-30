package com.eco_tech.eco_tech_e_commerce_site.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ModelTest {

    @Test
    void aNewListingStartsAsADraft() {
        assertThat(new Listing().getStatus()).isEqualTo(Listing.Status.draft);
    }

    @Test
    void aListingHoldsItsRelatedObjects() {
        Listing listing = new Listing();
        PhoneModel model = new PhoneModel();
        model.setBrand("Apple");
        ConditionGrade grade = new ConditionGrade();
        grade.setName("Very good");
        ListingScore score = new ListingScore();
        score.setTotalPts(88);
        User seller = new User();
        seller.setId(2);

        listing.setModel(model);
        listing.setGrade(grade);
        listing.setScore(score);
        listing.setSeller(seller);
        listing.setPrice(new BigDecimal("329.00"));

        assertThat(listing.getModel().getBrand()).isEqualTo("Apple");
        assertThat(listing.getGrade().getName()).isEqualTo("Very good");
        assertThat(listing.getScore().getTotalPts()).isEqualTo(88);
        assertThat(listing.getSeller().getId()).isEqualTo(2);
        assertThat(listing.getPrice()).isEqualByComparingTo("329");
    }

    @Test
    void booleanFieldsUseIsGetters() {
        PhoneModel model = new PhoneModel();
        model.setNfc(true);
        assertThat(model.isNfc()).isTrue();

        Listing listing = new Listing();
        listing.setHasCharger(true);
        assertThat(listing.isHasCharger()).isTrue();
        assertThat(listing.isFactoryReset()).isFalse();
    }

    @Test
    void userAccountTypesMatchTheDatabaseValues() {
        assertThat(User.AccountType.valueOf("personal")).isEqualTo(User.AccountType.personal);
        assertThat(User.AccountType.valueOf("business")).isEqualTo(User.AccountType.business);
    }

    @Test
    void listingStatusesMatchTheDatabaseValues() {
        assertThat(Listing.Status.valueOf("draft")).isEqualTo(Listing.Status.draft);
        assertThat(Listing.Status.valueOf("active")).isEqualTo(Listing.Status.active);
        assertThat(Listing.Status.valueOf("sold")).isEqualTo(Listing.Status.sold);
        assertThat(Listing.Status.valueOf("withdrawn")).isEqualTo(Listing.Status.withdrawn);
    }
}
