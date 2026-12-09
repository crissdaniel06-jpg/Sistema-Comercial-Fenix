package com.fenix.dp;

public class MovimientoInventario {
    private int id;
    private String fecha;
    private int productoId;
    private String productoSKU;
    private String productoNombre;
    private String tipoMovimiento; // ENTRADA_COMPRA, SALIDA_VENTA, AJUSTE_POSITIVO, AJUSTE_NEGATIVO, DEVOLUCION_VENTA
    private int cantidad;
    private int stockAnterior;
    private int stockPosterior;
    private String documentoOrigen;
    private String motivo;
    private int usuarioId;
    private String usuarioNombre;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoSKU() { return productoSKU; }
    public void setProductoSKU(String productoSKU) { this.productoSKU = productoSKU; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public int getStockAnterior() { return stockAnterior; }
    public void setStockAnterior(int stockAnterior) { this.stockAnterior = stockAnterior; }

    public int getStockPosterior() { return stockPosterior; }
    public void setStockPosterior(int stockPosterior) { this.stockPosterior = stockPosterior; }

    public String getDocumentoOrigen() { return documentoOrigen; }
    public void setDocumentoOrigen(String documentoOrigen) { this.documentoOrigen = documentoOrigen; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
}
