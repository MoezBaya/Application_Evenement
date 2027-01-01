package com.gestionevenements.ui.evenements;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.AvisRequete;
import com.gestionevenements.model.Avis;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.model.Seance;
import com.gestionevenements.model.Tarif;
import com.gestionevenements.ui.Annulation;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.Etoiles;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.util.Images;
import com.gestionevenements.util.Prix;
import com.gestionevenements.util.SessionManager;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetailEvenementActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private long evenementId;
    private MaterialButton boutonInscription;
    private int photo;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_detail_evenement);
        findViewById(R.id.boutonRetour).setOnClickListener(v -> finish());
        evenementId = getIntent().getLongExtra(Constantes.EXTRA_EVENEMENT_ID, 0);
        boutonInscription = findViewById(R.id.boutonInscription);

        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression),
                findViewById(R.id.boutonSupprimer));
        viewModel.getEvenement().observe(this, this::afficher);
        viewModel.getAvis().observe(this, this::afficherAvis);
        viewModel.getInscriptions().observe(this, liste -> afficherReservation());
        viewModel.getTermine().observe(this, termine -> {
            if (termine) {
                finish();
            }
        });
        configurerBoutons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        recharger();
    }

    private void recharger() {
        viewModel.chargerDetail(evenementId);
        viewModel.chargerAvis(evenementId);
        viewModel.chargerMesInscriptions();
    }

    private void configurerBoutons() {
        findViewById(R.id.boutonModifier)
                .setOnClickListener(v -> ouvrir(FormulaireEvenementActivity.class));
        findViewById(R.id.boutonParticipants)
                .setOnClickListener(v -> ouvrir(ParticipantsActivity.class));
        findViewById(R.id.boutonSupprimer).setOnClickListener(v -> confirmerSuppression());
        findViewById(R.id.boutonAvis).setOnClickListener(v -> saisirAvis());
    }

    private void afficher(Evenement e) {
        findViewById(R.id.contenu).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.texteTitre)).setText(e.titre);
        ((TextView) findViewById(R.id.texteDescription)).setText(e.description);
        ((TextView) findViewById(R.id.texteBadge)).setText(
                e.remise != null ? e.categorieNom + "  ·  -" + e.remise + "%" : e.categorieNom);
        ((TextView) findViewById(R.id.texteInfos)).setText(infos(e));
        afficherPhotos(e);
        configurerFavori(e);
        findViewById(R.id.boutonPartager).setOnClickListener(v -> partager(e));
        int visibilite = new SessionManager(this).peutGerer(e.organisateurId)
                ? View.VISIBLE : View.GONE;
        findViewById(R.id.boutonModifier).setVisibility(visibilite);
        findViewById(R.id.boutonSupprimer).setVisibility(visibilite);
        findViewById(R.id.boutonParticipants).setVisibility(visibilite);
        afficherReservation();
    }

    private String infos(Evenement e) {
        List<String> lignes = new ArrayList<>();
        if (e.nbAvis > 0) {
            lignes.add(String.format(Locale.FRANCE, "★ %.1f (%d avis)", e.noteMoyenne, e.nbAvis));
        }
        lignes.add("📍 " + (e.ville == null ? e.lieu : e.ville.libelle));
        for (Seance s : e.seances) {
            lignes.add("📅 " + FormatDate.lisible(s.date) + " · " + s.placesRestantes + " places");
        }
        for (Tarif t : e.tarifs) {
            double prix = t.prix * (100 - (e.remise == null ? 0 : e.remise)) / 100;
            lignes.add("🎟 " + t.libelle + " : " + Prix.format(prix));
        }
        if (e.tarifs.isEmpty()) {
            lignes.add("🎟 Gratuit");
        }
        lignes.add(getString(R.string.format_organisateur, e.organisateurNom));
        return String.join("\n", lignes);
    }

    // Story : toucher la photo passe à la suivante
    private void afficherPhotos(Evenement e) {
        List<String> urls = e.imageUrls;
        LinearLayout barres = findViewById(R.id.barresStory);
        barres.removeAllViews();
        photo = urls.isEmpty() ? 0 : photo % urls.size();
        for (int i = 0; urls.size() > 1 && i < urls.size(); i++) {
            View barre = new View(this);
            LinearLayout.LayoutParams taille = new LinearLayout.LayoutParams(0, 8, 1);
            taille.setMargins(4, 0, 4, 0);
            barre.setBackgroundColor(i <= photo ? 0xFFFFFFFF : 0x66FFFFFF);
            barres.addView(barre, taille);
        }
        Images.charger(findViewById(R.id.image),
                urls.isEmpty() ? e.imageUrl : urls.get(photo));
        findViewById(R.id.image).setOnClickListener(v -> {
            photo++;
            afficherPhotos(e);
        });
    }

    // Réservation de l'utilisateur pour cet événement, si elle est active
    private Reservation maReservation() {
        List<Reservation> liste = viewModel.getInscriptions().getValue();
        if (liste != null) {
            for (Reservation r : liste) {
                if (r.evenement.id == evenementId && "CONFIRMEE".equals(r.statut)) {
                    return r;
                }
            }
        }
        return null;
    }

    private void afficherReservation() {
        Evenement e = viewModel.getEvenement().getValue();
        if (e == null) {
            return;
        }
        Reservation r = maReservation();
        MaterialButton boutonAvis = findViewById(R.id.boutonAvis);
        boutonAvis.setEnabled(e.inscrit);
        boutonAvis.setText(e.inscrit ? R.string.donner_avis : R.string.avis_apres_reservation);
        boolean complet = true;
        String maintenant = java.time.LocalDateTime.now().toString();
        for (Seance s : e.seances) {
            complet &= s.placesRestantes <= 0 || s.date.compareTo(maintenant) <= 0;
        }
        if (e.inscrit) {
            boutonInscription.setText(R.string.annuler_inscription);
            boutonInscription.setEnabled(r != null && !r.expire);
            boutonInscription.setOnClickListener(v -> Annulation.confirmer(this, r,
                    () -> viewModel.annulerInscription(e.id, this::recharger)));
        } else {
            boutonInscription.setText(complet ? R.string.indisponible : R.string.sinscrire);
            boutonInscription.setEnabled(!complet);
            boutonInscription.setOnClickListener(v -> ouvrir(ReservationActivity.class));
        }
    }

    private void afficherAvis(List<Avis> liste) {
        double somme = 0;
        for (Avis a : liste) {
            somme += a.note;
        }
        double moyenne = liste.isEmpty() ? 0 : somme / liste.size();
        ((TextView) findViewById(R.id.texteMoyenne)).setText(liste.isEmpty()
                ? Etoiles.texte(0) + "  Aucun avis"
                : String.format(Locale.FRANCE, "%s  %.1f / 5  (%d avis)",
                        Etoiles.texte(moyenne), moyenne, liste.size()));

        LinearLayout bloc = findViewById(R.id.listeAvis);
        bloc.removeAllViews();
        SessionManager session = new SessionManager(this);
        for (Avis a : liste) {
            TextView ligne = new TextView(this);
            ligne.setPadding(0, 16, 0, 16);
            ligne.setText(a.auteur + "   " + Etoiles.texte(a.note)
                    + (a.commentaire == null || a.commentaire.isEmpty() ? "" : "\n" + a.commentaire));
            if (session.estAdmin() || session.getUtilisateurId() == a.utilisateurId) {
                ligne.setOnLongClickListener(v -> {
                    new MaterialAlertDialogBuilder(this)
                            .setMessage(R.string.supprimer_avis)
                            .setPositiveButton(R.string.supprimer,
                                    (d, i) -> viewModel.supprimerAvis(a.id, this::recharger))
                            .setNegativeButton(R.string.annuler, null)
                            .show();
                    return true;
                });
            }
            bloc.addView(ligne);
        }
    }

    private void saisirAvis() {
        View vue = getLayoutInflater().inflate(R.layout.dialogue_avis, null);
        EditText commentaire = vue.findViewById(R.id.champCommentaire);
        int[] note = {5};
        // Reprendre mon avis précédent s'il existe
        long moi = new SessionManager(this).getUtilisateurId();
        List<Avis> liste = viewModel.getAvis().getValue();
        if (liste != null) {
            for (Avis a : liste) {
                if (a.utilisateurId == moi) {
                    note[0] = a.note;
                    commentaire.setText(a.commentaire);
                }
            }
        }
        Etoiles.choisir(vue.findViewById(R.id.etoiles), note[0], choix -> note[0] = choix);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.donner_avis)
                .setView(vue)
                .setPositiveButton(R.string.enregistrer, (d, i) -> viewModel.donnerAvis(
                        evenementId,
                        new AvisRequete(note[0], texte(commentaire)),
                        this::recharger))
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void configurerFavori(Evenement e) {
        ImageButton bouton = findViewById(R.id.boutonFavori);
        bouton.setImageResource(e.favori ? R.drawable.ic_coeur_plein : R.drawable.ic_coeur);
        bouton.setOnClickListener(v -> viewModel.basculerFavori(
                e.id, e.favori, () -> viewModel.chargerDetail(e.id)));
    }

    private void partager(Evenement e) {
        String message = String.join("\n", e.titre, FormatDate.lisible(e.prochaine()),
                e.ville == null ? "" : e.ville.libelle);
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, message), getString(R.string.partager)));
    }

    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.confirmer_suppression)
                .setPositiveButton(R.string.supprimer,
                        (d, i) -> viewModel.supprimer(evenementId))
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void ouvrir(Class<?> ecran) {
        startActivity(new Intent(this, ecran)
                .putExtra(Constantes.EXTRA_EVENEMENT_ID, evenementId));
    }
}
