package com.yourteam.phonemarketplace.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "components")
@Getter @Setter @NoArgsConstructor
public class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "component_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "model_id")
    private PhoneModel model;

    @Column(name = "component")
    private String name;            // e.g. "Display"

    private String description;

    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;        // where it comes from (can be null)

    private boolean replaceable;

    private BigDecimal cost;
}
