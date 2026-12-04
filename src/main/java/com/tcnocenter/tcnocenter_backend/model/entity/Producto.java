package com.tcnocenter.tcnocenter_backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "productos",
        uniqueConstraints = @UniqueConstraint(
                name = "productos_marca_modelo_unico",
                columnNames = {"id_marca", "modelo"}
        )
)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_marca", nullable = false)
    private Marca marca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etiqueta")
    private Etiqueta etiqueta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 255)
    private String nombre;

    @Column(nullable = false, length = 160)
    private String modelo;

    @Column(length = 100, unique = true)
    private String sku;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(precision = 7, scale = 2)
    private BigDecimal camara;

    @Column(length = 80)
    private String os;

    @Column(length = 100)
    private String pantalla;

    @Column(name = "producto_url", columnDefinition = "TEXT")
    private String productoUrl;

    @Column(nullable = false)
    private Boolean estado = true;

    /**
     * Mantenido automáticamente por el trigger producto_variantes_actualizar_stock_total.
     * Solo lectura desde Java.
     */
    @Column(name = "stock_total", nullable = false, insertable = false, updatable = false)
    private Long stockTotal;

    @Column(name = "creado_en", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime actualizadoEn;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductoVariante> variantes = new ArrayList<>();

    public Producto() {}

    public void agregarVariante(ProductoVariante variante) {
        variantes.add(variante);
        variante.setProducto(this);
    }

    public Long getId() { return id; }
    public Marca getMarca() { return marca; }
    public void setMarca(Marca marca) { this.marca = marca; }
    public Etiqueta getEtiqueta() { return etiqueta; }
    public void setEtiqueta(Etiqueta etiqueta) { this.etiqueta = etiqueta; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getCamara() { return camara; }
    public void setCamara(BigDecimal camara) { this.camara = camara; }
    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }
    public String getPantalla() { return pantalla; }
    public void setPantalla(String pantalla) { this.pantalla = pantalla; }
    public String getProductoUrl() { return productoUrl; }
    public void setProductoUrl(String productoUrl) { this.productoUrl = productoUrl; }
    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
    public Long getStockTotal() { return stockTotal; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }
    public OffsetDateTime getActualizadoEn() { return actualizadoEn; }
    public List<ProductoVariante> getVariantes() { return variantes; }
}
