package com.gestionevenements.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inscriptions")
@Getter
@Setter
@NoArgsConstructor
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evenement_id")
    private Evenement evenement;

    @Enumerated(EnumType.STRING)
    private StatutInscription statut;

    @Column(name = "date_inscription")
    private LocalDateTime dateInscription;

    @Column(name = "date_presence")
    private LocalDateTime datePresence;

    @Column(name = "date_seance")
    private LocalDateTime dateSeance;

    @Column(name = "nb_personnes")
    private Integer nbPersonnes;

    @Column(length = 500)
    private String detail;

    @Column(precision = 12, scale = 3)
    private BigDecimal montant;

    @Column(name = "montant_rembourse", precision = 12, scale = 3)
    private BigDecimal montantRembourse;

    public int personnes() {
        return nbPersonnes == null ? 1 : nbPersonnes;
    }

    public LocalDateTime seance() {
        return dateSeance != null ? dateSeance : evenement.getDateDebut();
    }

    public BigDecimal montantPaye() {
        return montant == null ? BigDecimal.ZERO : montant;
    }
}
