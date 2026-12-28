package com.gestionevenements.ui;

import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.gestionevenements.R;
import com.gestionevenements.ui.auth.LoginActivity;
import com.gestionevenements.util.SessionManager;
import com.gestionevenements.viewmodel.BaseViewModel;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public abstract class BaseActivity extends AppCompatActivity {

    // Lie la ProgressBar, les Toast et la redirection au ViewModel
    protected void observerEtat(BaseViewModel viewModel, View progression, View... boutons) {
        viewModel.getChargement().observe(this, enCours -> {
            progression.setVisibility(enCours ? View.VISIBLE : View.GONE);
            for (View bouton : boutons) {
                bouton.setEnabled(!enCours);
            }
        });
        viewModel.getMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                viewModel.effacerMessage();
            }
        });
        viewModel.getSessionExpiree().observe(this, expiree -> {
            if (expiree) {
                Toast.makeText(this, R.string.session_expiree, Toast.LENGTH_LONG).show();
                if (viewModel instanceof EvenementViewModel) {
                    ((EvenementViewModel) viewModel).viderCache();
                }
                revenirALaConnexion();
            }
        });
    }

    protected void revenirALaConnexion() {
        new SessionManager(this).deconnecter();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    // Affiche la flèche de retour
    protected void activerRetour(MaterialToolbar barre) {
        barre.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        barre.setNavigationOnClickListener(v -> finish());
    }

    protected String texte(EditText champ) {
        return champ.getText().toString().trim();
    }

    // Affiche une erreur sur le champ s'il est vide
    protected boolean estRempli(EditText champ) {
        if (texte(champ).isEmpty()) {
            champ.setError(getString(R.string.champ_obligatoire));
            return false;
        }
        return true;
    }
}
