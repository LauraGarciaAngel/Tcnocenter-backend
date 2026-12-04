package com.tcnocenter.tcnocenter_backend.model.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "mensajes_contacto")
public class MensajeContacto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje")
    private Long id;
    @Column(nullable = false, length = 255)
    private String nombre;
    @Column(nullable = false, length = 255)
    private String correo;
    @Column(length = 25)
    private String telefono;
    @Column(nullable = false, length = 40)
    private String motivo;
    @Column(nullable = false, length = 500)
    private String mensaje;
    @Column(nullable = false)
    private boolean leido;
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn = OffsetDateTime.now();

    protected MensajeContacto() {}

    public MensajeContacto(String nombre, String correo, String telefono, String motivo, String mensaje) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.motivo = motivo;
        this.mensaje = mensaje;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getMotivo() { return motivo; }
    public String getMensaje() { return mensaje; }
    public boolean isLeido() { return leido; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }

    public void marcarLeido() {
        leido = true;
    }
}
