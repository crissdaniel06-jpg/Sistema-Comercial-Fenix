package com.fenix.dp;

public class DetalleCompra {
    private int id;
    private int compraId;
    private int productoId;
    private String productoSKU;
    private String productoNombre;
    private int cantidad;
    private double costoUnitario;
    private double subtotal;

    public DetalleCompra() {}

    public DetalleCompra(int productoId, String productoSKU, String productoNombre, int cantidad, double costoUnitario) {
        this.productoId = productoId;
        this.productoSKU = productoSKU;
        this.productoNombre = productoNombre;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.subtotal = Math.round(cantidad * costoUnitario * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompraId() { return compraId; }
    public void setCompraId(int compraId) { this.compraId = compraId; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoSKU() { return productoSKU; }
    public void setProductoSKU(String productoSKU) { this.productoSKU = productoSKU; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(double costoUnitario) { this.costoUnitario = costoUnitario; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
