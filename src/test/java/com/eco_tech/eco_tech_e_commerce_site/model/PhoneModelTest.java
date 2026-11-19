package com.eco_tech.eco_tech_e_commerce_site.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PhoneModelTest {

    @Test
    void coloursAreSplitOnCommas() {
        PhoneModel model = new PhoneModel();
        model.setColours("Black, Soothing Sea , Peach Fuzz");
        assertThat(model.getColourList()).containsExactly("Black", "Soothing Sea", "Peach Fuzz");
    }

    @Test
    void ramAndStorageAreTurnedIntoNumbers() {
        PhoneModel model = new PhoneModel();
        model.setRamOptions("8GB / 12GB");
        model.setStorageOptions("128 / 256 / 1024");
        assertThat(model.getRamList()).containsExactly(8, 12);
        assertThat(model.getStorageList()).containsExactly(128, 256, 1024);
    }

    @Test
    void missingOptionsGiveEmptyLists() {
        PhoneModel model = new PhoneModel();
        assertThat(model.getColourList()).isEmpty();
        assertThat(model.getRamList()).isEmpty();
        assertThat(model.getStorageList()).isEmpty();
    }
}
