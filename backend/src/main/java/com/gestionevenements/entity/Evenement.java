package com.gestionevenements.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "evenements")
@Getter
@Setter
@NoArgsConstructor
public class Evenement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(30)")
    private Ville ville;

    @Column(name = "date_debut")
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    private int capacite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisateur_id")
    private Utilisateur organisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @ElementCollection
    @CollectionTable(name = "evenement_tarifs", joinColumns = @JoinColumn(name = "evenement_id"))
    private List<Tarif> tarifs = new ArrayList<>();

    // Dates supplémentaires, en plus de dateDebut
    @ElementCollection
    @CollectionTable(name = "evenement_dates", joinColumns = @JoinColumn(name = "evenement_id"))
    @Column(name = "date_seance")
    private List<LocalDateTime> autresDates = new ArrayList<>();

    @Column(name = "max_par_commande")
    private Integer maxParCommande;

    private Integer remise;

    @Column(name = "date_promo")
    private LocalDateTime datePromo;

    public List<LocalDateTime> seances() {
        List<LocalDateTime> toutes = new ArrayList<>(autresDates);
        toutes.add(dateDebut);
        return toutes.stream().distinct().sorted().toList();
    }

    // Dernière publication : création ou nouvelle promo
    public LocalDateTime datePublication() {
        return datePromo != null && datePromo.isAfter(dateCreation) ? datePromo : dateCreation;
    }

    @OneToMany(mappedBy = "evenement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ImageEvenement> images = new ArrayList<>();
}
