package com.gestionevenements.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "images_evenement")
@Getter
@Setter
@NoArgsConstructor
public class ImageEvenement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evenement_id")
    private Evenement evenement;

    private String url;

    public ImageEvenement(Evenement evenement, String url) {
        this.evenement = evenement;
        this.url = url;
    }
}
