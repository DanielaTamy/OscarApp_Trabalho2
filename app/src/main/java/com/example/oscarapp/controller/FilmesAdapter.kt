package com.example.oscarapp.controller

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.oscarapp.R
import com.example.oscarapp.model.Filme

class FilmesAdapter(
    private val filmes: List<Filme>,
    private val aoClicar: (Filme) -> Unit
) : RecyclerView.Adapter<FilmesAdapter.FilmeViewHolder>() {

    inner class FilmeViewHolder(item: View) : RecyclerView.ViewHolder(item) {

        private val nome = item.findViewById<TextView>(R.id.nome_filme)
        private val genero = item.findViewById<TextView>(R.id.genero_filme)
        private val imagem = item.findViewById<ImageView>(R.id.poster_filme)

        fun bind(filme: Filme) {
            nome.text = filme.nome
            genero.text = filme.genero

            PosterFilme.exibir(imagem, filme)

            itemView.setOnClickListener {
                aoClicar(filme)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FilmeViewHolder {
        val item = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filme, parent, false)

        return FilmeViewHolder(item)
    }

    override fun onBindViewHolder(
        holder: FilmeViewHolder,
        position: Int
    ) {
        holder.bind(filmes[position])
    }

    override fun getItemCount(): Int = filmes.size
}