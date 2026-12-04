package com.tcnocenter.tcnocenter_backend.model.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "items_pedidos")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_pedido")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_variante_id", nullable = false)
    private ProductoVariante variante;

    @Column(name = "nombre_producto", nullable = false, length = 255)
    private String nombreProducto;

    @Column(name = "sku_variante", length = 100)
    private String skuVariante;

    @Column(nullable = false, length = 80)
    private String color;

    @Column(nullable = false)
    private Integer almacenamiento;

    @Column(nullable = false)
    private Integer ram;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 14, scale = 2)
    private BigDecimal precioUnitario;

    @Column(insertable = false, updatable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    public ItemPedido() {}

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public ProductoVariante getVariante() { return variante; }
    public void setVariante(ProductoVariante variante) { this.variante = variante; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public String getSkuVariante() { return skuVariante; }
    public void setSkuVariante(String skuVariante) { this.skuVariante = skuVariante; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Integer getAlmacenamiento() { return almacenamiento; }
    public void setAlmacenamiento(Integer almacenamiento) { this.almacenamiento = almacenamiento; }
    public Integer getRam() { return ram; }
    public void setRam(Integer ram) { this.ram = ram; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
}
