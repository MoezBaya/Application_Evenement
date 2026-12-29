package com.gestionevenements.util;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.gestionevenements.R;

public final class Images {

    private Images() {
    }

    public static void charger(ImageView vue, String url) {
        // Les images envoyées au serveur ont un chemin relatif : /api/images/...
        String adresse = url != null && url.startsWith("/")
                ? Constantes.URL_API + url.substring(1)
                : url;
        Glide.with(vue)
                .load(adresse)
                .centerCrop()
                .placeholder(R.drawable.fond_image)
                .error(R.drawable.fond_image)
                .into(vue);
    }
}
