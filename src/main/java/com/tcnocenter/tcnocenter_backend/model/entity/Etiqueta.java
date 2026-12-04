package com.tcnocenter.tcnocenter_backend.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "etiquetas")
public class Etiqueta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etiqueta")
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(length = 30)
    private String color;

    @Column(name = "etiqueta_url", columnDefinition = "TEXT")
    private String etiquetaUrl;

    @Column(nullable = false)
    private Boolean estado = true;

    public Etiqueta() {}

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getEtiquetaUrl() { return etiquetaUrl; }
    public void setEtiquetaUrl(String etiquetaUrl) { this.etiquetaUrl = etiquetaUrl; }
    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
