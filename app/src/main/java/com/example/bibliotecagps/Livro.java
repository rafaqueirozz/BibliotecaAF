package com.example.bibliotecagps;

public class Livro {

    private String id;
    private String titulo;
    private String autor;
    private String anoPublicacao;
    private String editora;
    private String situacao;   // biblioteca, livraria, aula, etc.
    private String status;     // Quero ler, Lendo, Concluído
    private String observacao;
    private double latitude;
    private double longitude;

    // Construtor vazio - obrigatório para o Firebase
    public Livro() {}

    public Livro(String titulo, String autor, String anoPublicacao,
                 String editora, String situacao, String status,
                 String observacao, double latitude, double longitude) {
        this.titulo = titulo;
        this.autor = autor;
        this.anoPublicacao = anoPublicacao;
        this.editora = editora;
        this.situacao = situacao;
        this.status = status;
        this.observacao = observacao;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(String anoPublicacao) { this.anoPublicacao = anoPublicacao; }

    public String getEditora() { return editora; }
    public void setEditora(String editora) { this.editora = editora; }

    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
