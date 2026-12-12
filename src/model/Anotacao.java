package model;

import java.time.LocalDateTime;

public class Anotacao {

    private int id;
    private String titulo;
    private String texto;
    private LocalDateTime dataCriacao;
    private String categoria;
    private boolean favorito;

    // Construtor antigo
    public Anotacao(int id, String titulo, String texto, LocalDateTime dataCriacao) {
        this(id, titulo, texto, dataCriacao, "Outros", false);
    }

    // Novo construtor
    public Anotacao(int id, String titulo, String texto, LocalDateTime dataCriacao,
                    String categoria, boolean favorito) {

        this.id = id;
        this.titulo = titulo;
        this.texto = texto;
        this.dataCriacao = dataCriacao;
        this.categoria = categoria;
        this.favorito = favorito;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    @Override
    public String toString() {
        return titulo;
    }
}