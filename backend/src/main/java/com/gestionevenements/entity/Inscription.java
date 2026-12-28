package com.gestionevenements.entity;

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
}
