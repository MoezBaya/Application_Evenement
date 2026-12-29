package com.gestionevenements.ui;

import android.net.Uri;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.function.Consumer;

/** Ouvre la galerie du téléphone (aucune permission nécessaire). À créer dans onCreate. */
public class SelecteurImage {

    private final ActivityResultLauncher<PickVisualMediaRequest> lanceur;

    public SelecteurImage(ComponentActivity activite, Consumer<Uri> resultat) {
        lanceur = activite.registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(), uri -> {
                    if (uri != null) {
                        resultat.accept(uri);
                    }
                });
    }

    public void ouvrir() {
        lanceur.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }
}
