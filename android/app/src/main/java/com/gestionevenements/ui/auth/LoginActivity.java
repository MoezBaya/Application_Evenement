package com.gestionevenements.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import androidx.lifecycle.ViewModelProvider;
import com.gestionevenements.R;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.evenements.ListeEvenementsActivity;
import com.gestionevenements.util.SessionManager;
import com.gestionevenements.viewmodel.AuthViewModel;

public class LoginActivity extends BaseActivity {

    private EditText champEmail;
    private EditText champMotDePasse;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (new SessionManager(this).estConnecte()) {
            ouvrirListe();
            return;
        }
        setContentView(R.layout.activity_login);
        champEmail = findViewById(R.id.champEmail);
        champMotDePasse = findViewById(R.id.champMotDePasse);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression),
                findViewById(R.id.boutonConnexion));
        viewModel.getSucces().observe(this, succes -> {
            if (succes) {
                ouvrirListe();
            }
        });

        findViewById(R.id.boutonConnexion).setOnClickListener(v -> seConnecter());
        findViewById(R.id.lienInscription).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void seConnecter() {
        if (estRempli(champEmail) & estRempli(champMotDePasse)) {
            viewModel.connecter(texte(champEmail), champMotDePasse.getText().toString());
        }
    }

    private void ouvrirListe() {
        startActivity(new Intent(this, ListeEvenementsActivity.class));
        finish();
    }
}
