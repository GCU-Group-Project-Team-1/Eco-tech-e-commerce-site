package com.eco_tech.eco_tech_e_commerce_site.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// one row of phone_model: the specs shared by every listing of this phone
public class PhoneModel {

    private Integer id;
    private String brand;
    private String modelName;
    private LocalDate releaseDate;
    private BigDecimal repairabilityIndex;
    private String energyClass;
    private String os;
    private BigDecimal displaySizeIn;
    private String displayResolution;
    private String displayType;
    private String dimensions;
    private BigDecimal weightG;
    private String colours;
    private String chipset;
    private String cpu;
    private String gpu;
    private String ramOptions;
    private String storageOptions;
    private Integer batteryMah;
    private String usb;
    private boolean nfc;
    private String video;
    private String sensors;
    private String imageUrl;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public BigDecimal getRepairabilityIndex() { return repairabilityIndex; }
    public void setRepairabilityIndex(BigDecimal repairabilityIndex) { this.repairabilityIndex = repairabilityIndex; }

    public String getEnergyClass() { return energyClass; }
    public void setEnergyClass(String energyClass) { this.energyClass = energyClass; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public BigDecimal getDisplaySizeIn() { return displaySizeIn; }
    public void setDisplaySizeIn(BigDecimal displaySizeIn) { this.displaySizeIn = displaySizeIn; }

    public String getDisplayResolution() { return displayResolution; }
    public void setDisplayResolution(String displayResolution) { this.displayResolution = displayResolution; }

    public String getDisplayType() { return displayType; }
    public void setDisplayType(String displayType) { this.displayType = displayType; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public BigDecimal getWeightG() { return weightG; }
    public void setWeightG(BigDecimal weightG) { this.weightG = weightG; }

    public String getColours() { return colours; }
    public void setColours(String colours) { this.colours = colours; }

    public String getChipset() { return chipset; }
    public void setChipset(String chipset) { this.chipset = chipset; }

    public String getCpu() { return cpu; }
    public void setCpu(String cpu) { this.cpu = cpu; }

    public String getGpu() { return gpu; }
    public void setGpu(String gpu) { this.gpu = gpu; }

    public String getRamOptions() { return ramOptions; }
    public void setRamOptions(String ramOptions) { this.ramOptions = ramOptions; }

    public Integer getBatteryMah() { return batteryMah; }
    public void setBatteryMah(Integer batteryMah) { this.batteryMah = batteryMah; }

    public String getUsb() { return usb; }
    public void setUsb(String usb) { this.usb = usb; }

    public boolean isNfc() { return nfc; }
    public void setNfc(boolean nfc) { this.nfc = nfc; }

    public String getVideo() { return video; }
    public void setVideo(String video) { this.video = video; }

    public String getSensors() { return sensors; }
    public void setSensors(String sensors) { this.sensors = sensors; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getStorageOptions() { return storageOptions; }
    public void setStorageOptions(String storageOptions) { this.storageOptions = storageOptions; }

    // "Black, Soothing Sea, Peach Fuzz" -> [Black, Soothing Sea, Peach Fuzz]
    public List<String> getColourList() {
        List<String> list = new ArrayList<>();
        if (colours == null) return list;
        for (String colour : colours.split(",")) {
            if (!colour.isBlank()) list.add(colour.trim());
        }
        return list;
    }

    // "8GB / 12GB" -> [8, 12]
    public List<Integer> getRamList() {
        return numbers(ramOptions);
    }

    // "128 / 256 / 1024" -> [128, 256, 1024]
    public List<Integer> getStorageList() {
        return numbers(storageOptions);
    }

    private static List<Integer> numbers(String text) {
        List<Integer> list = new ArrayList<>();
        if (text == null) return list;
        for (String part : text.split("/")) {
            String digits = part.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) list.add(Integer.valueOf(digits));
        }
        return list;
    }
}
