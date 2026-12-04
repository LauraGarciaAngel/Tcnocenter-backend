package com.tcnocenter.tcnocenter_backend.model.entity;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoResena;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "resenas")
public class Resena {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resena")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;
    @Column(columnDefinition = "TEXT")
    private String comentario;
    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal puntuacion;
    @Convert(converter = EstadoResena.Conversor.class)
    @Column(nullable = false, length = 20)
    private EstadoResena estado = EstadoResena.PENDIENTE;
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn = OffsetDateTime.now();

    protected Resena() {}

    public Resena(Usuario usuario, Producto producto, String comentario, BigDecimal puntuacion) {
        this.usuario = usuario;
        this.producto = producto;
        this.comentario = comentario;
        this.puntuacion = puntuacion;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Producto getProducto() { return producto; }
    public String getComentario() { return comentario; }
    public BigDecimal getPuntuacion() { return puntuacion; }
    public EstadoResena getEstado() { return estado; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }
    public void setEstado(EstadoResena estado) { this.estado = estado; }
}

