package com.tcnocenter.tcnocenter_backend.model.entity;

import com.tcnocenter.tcnocenter_backend.model.converter.EstadoCarritoConverter;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "carritos")
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrito")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "token_invitado", unique = true)
    private UUID tokenInvitado;

    @Convert(converter = EstadoCarritoConverter.class)
    @Column(nullable = false, length = 20)
    private EstadoCarrito estado = EstadoCarrito.ACTIVO;

    @Column(name = "creado_en", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private OffsetDateTime actualizadoEn;

    @OneToMany(mappedBy = "carrito", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemCarrito> items = new ArrayList<>();

    public Carrito() {}

    @PrePersist
    private void validarPropietario() {
        if ((usuario == null) == (tokenInvitado == null)) {
            throw new IllegalStateException("El carrito debe pertenecer a un usuario o a un invitado, pero no a ambos");
        }
        if (actualizadoEn == null) actualizadoEn = OffsetDateTime.now();
    }

    @PreUpdate
    private void actualizarFecha() {
        validarPropietario();
        actualizadoEn = OffsetDateTime.now();
    }

    public void agregarItem(ItemCarrito item) {
        items.add(item);
        item.setCarrito(this);
        marcarActualizado();
    }

    public void quitarItem(ItemCarrito item) {
        items.remove(item);
        marcarActualizado();
    }

    public void marcarActualizado() { actualizadoEn = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) this.tokenInvitado = null;
    }
    public UUID getTokenInvitado() { return tokenInvitado; }
    public void setTokenInvitado(UUID tokenInvitado) {
        this.tokenInvitado = tokenInvitado;
        if (tokenInvitado != null) this.usuario = null;
    }
    public EstadoCarrito getEstado() { return estado; }
    public void setEstado(EstadoCarrito estado) { this.estado = estado; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }
    public OffsetDateTime getActualizadoEn() { return actualizadoEn; }
    public List<ItemCarrito> getItems() { return items; }
}
