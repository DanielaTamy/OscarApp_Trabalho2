package com.example.oscarapp.controller

import android.widget.ImageView
import com.example.oscarapp.R
import com.example.oscarapp.model.Filme
import com.squareup.picasso.Picasso

object PosterFilme {

    fun exibir(imagem: ImageView, filme: Filme) {
        Picasso.get().cancelRequest(imagem)

        if (filme.foto.isNotBlank()) {
            Picasso.get()
                .load(filme.foto)
                .fit()
                .centerInside()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imagem)

        } else if (filme.nome.trim().equals("Vingadores", ignoreCase = true)) {
            imagem.setImageResource(R.drawable.poster_vingadores)

        } else {
            imagem.setImageResource(android.R.drawable.ic_menu_report_image)
        }
    }
}