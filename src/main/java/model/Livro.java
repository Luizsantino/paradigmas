package model;

public class Livro {
    private final String identificador;
    private final String titulo;
    private final String autor;
    private final String categoria;

    public Livro(String identificador, String titulo, String autor, String categoria) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getCategoria() {
        return categoria;
    }
}