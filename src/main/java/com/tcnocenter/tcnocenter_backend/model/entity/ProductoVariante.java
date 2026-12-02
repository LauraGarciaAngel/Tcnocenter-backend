package com.tcnocenter.tcnocenter_backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
        name = "producto_variantes",
        uniqueConstraints = @UniqueConstraint(
                name = "producto_variante_unica",
                columnNames = {"id_producto", "almacenamiento", "ram", "id_color"}
        )
)
public class ProductoVariante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto_variante")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_color", nullable = false)
    private Color color;

    @Column(nullable = false)
    private Integer almacenamiento;

    @Column(nullable = false)
    private Integer ram;

    @Column(name = "sku_variante", length = 100, unique = true)
    private String skuVariante;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precio;

    @Column(name = "precio_anterior", precision = 14, scale = 2)
    private BigDecimal precioAnterior;

    /**
     * Columna GENERATED ALWAYS AS (...) STORED en PostgreSQL. Solo lectura.
     */
    @Column(precision = 5, scale = 2, insertable = false, updatable = false)
    private BigDecimal descuento;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(nullable = false)
    private Boolean estado = true;

    public ProductoVariante() {}

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public Integer getAlmacenamiento() { return almacenamiento; }
    public void setAlmacenamiento(Integer almacenamiento) { this.almacenamiento = almacenamiento; }
    public Integer getRam() { return ram; }
    public void setRam(Integer ram) { this.ram = ram; }
    public String getSkuVariante() { return skuVariante; }
    public void setSkuVariante(String skuVariante) { this.skuVariante = skuVariante; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getPrecioAnterior() { return precioAnterior; }
    public void setPrecioAnterior(BigDecimal precioAnterior) { this.precioAnterior = precioAnterior; }
    public BigDecimal getDescuento() { return descuento; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
