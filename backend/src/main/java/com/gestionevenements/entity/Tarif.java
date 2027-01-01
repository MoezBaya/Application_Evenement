package com.gestionevenements.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/** Catégorie de billet : "Adulte", "Enfant"... */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Tarif {

    @Column(length = 60)
    private String libelle;

    @Column(precision = 10, scale = 3)
    private BigDecimal prix;
}
