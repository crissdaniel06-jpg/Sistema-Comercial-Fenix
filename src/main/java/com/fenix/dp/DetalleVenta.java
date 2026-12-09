package com.fenix.dp;

public class DetalleVenta {
    private int id;
    private int ventaId;
    private int productoId;
    private String productoSKU;
    private String productoNombre;
    private String productoMarca;
    private String productoModelo;
    private int mesesGarantia;
    private boolean gravaIVA;
    private int cantidad;
    private String numeroSerie;
    private double precioUnitario;
    private double descuentoLinea;
    private double subtotal;

    public DetalleVenta() {}

    public DetalleVenta(Producto p, int cantidad, String numeroSerie, double descuentoLinea) {
        this.productoId = p.getId();
        this.productoSKU = p.getCodigoSKU();
        this.productoNombre = p.getNombre();
        this.productoMarca = p.getMarca();
        this.productoModelo = p.getModelo();
        this.mesesGarantia = p.getMesesGarantia();
        this.gravaIVA = p.isGravaIVA();
        this.cantidad = cantidad;
        this.numeroSerie = numeroSerie == null ? "" : numeroSerie.trim();
        this.precioUnitario = p.getPrecioVenta();
        this.descuentoLinea = descuentoLinea;
        this.subtotal = Math.round(((cantidad * precioUnitario) - descuentoLinea) * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVentaId() { return ventaId; }
    public void setVentaId(int ventaId) { this.ventaId = ventaId; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoSKU() { return productoSKU; }
    public void setProductoSKU(String productoSKU) { this.productoSKU = productoSKU; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public String getProductoMarca() { return productoMarca; }
    public void setProductoMarca(String productoMarca) { this.productoMarca = productoMarca; }

    public String getProductoModelo() { return productoModelo; }
    public void setProductoModelo(String productoModelo) { this.productoModelo = productoModelo; }

    public int getMesesGarantia() { return mesesGarantia; }
    public void setMesesGarantia(int mesesGarantia) { this.mesesGarantia = mesesGarantia; }

    public boolean isGravaIVA() { return gravaIVA; }
    public void setGravaIVA(boolean gravaIVA) { this.gravaIVA = gravaIVA; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getDescuentoLinea() { return descuentoLinea; }
    public void setDescuentoLinea(double descuentoLinea) { this.descuentoLinea = descuentoLinea; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
