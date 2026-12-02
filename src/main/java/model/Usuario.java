package model;

public class Usuario {
    private final String identificador;
    private final String nome;
    private final String matricula;

    public Usuario(String identificador, String nome, String matricula) {
        this.identificador = identificador;
        this.nome = nome;
        this.matricula = matricula;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }
}