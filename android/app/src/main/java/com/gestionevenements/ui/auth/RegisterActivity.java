package com.gestionevenements.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;
import com.gestionevenements.R;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.viewmodel.AuthViewModel;

/** Écran de création de compte. */
public class RegisterActivity extends BaseActivity {

    private EditText champNom;
    private EditText champEmail;
    private EditText champMotDePasse;
    private EditText champConfirmation;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_register);
        champNom = findViewById(R.id.champNom);
        champEmail = findViewById(R.id.champEmail);
        champMotDePasse = findViewById(R.id.champMotDePasse);
        champConfirmation = findViewById(R.id.champConfirmation);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression),
                findViewById(R.id.boutonInscription));
        viewModel.getSucces().observe(this, succes -> {
            if (succes) {
                // Retour à l'écran de connexion, resté ouvert en dessous
                Toast.makeText(this, R.string.compte_cree, Toast.LENGTH_LONG).show();
                finish();
            }
        });
        findViewById(R.id.boutonInscription).setOnClickListener(v -> sinscrire());
    }

    private void sinscrire() {
        if (!formulaireValide()) {
            return;
        }
        viewModel.inscrire(texte(champNom), texte(champEmail),
                champMotDePasse.getText().toString());
    }

    private boolean formulaireValide() {
        if (!(estRempli(champNom) & estRempli(champEmail) & estRempli(champMotDePasse))) {
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(texte(champEmail)).matches()) {
            champEmail.setError(getString(R.string.email_invalide));
            return false;
        }
        String motDePasse = champMotDePasse.getText().toString();
        if (motDePasse.length() < 8) {
            champMotDePasse.setError(getString(R.string.mot_de_passe_court));
            return false;
        }
        if (!motDePasse.equals(champConfirmation.getText().toString())) {
            champConfirmation.setError(getString(R.string.mots_de_passe_differents));
            return false;
        }
        return true;
    }
}
