package com.fenix.dp;

public class Producto {
    private int id;
    private String codigoSKU;
    private String nombre;
    private String marca;
    private String modelo;
    private String descripcion;
    private int categoriaId;
    private String categoriaNombre;
    private String unidadMedida;
    private int mesesGarantia;
    private double precioCosto;
    private double precioVenta;
    private int stockActual;
    private int stockMinimo;
    private boolean gravaIVA;
    private boolean activo;

    public Producto() {
        this.unidadMedida = "Unidad";
        this.mesesGarantia = 12;
        this.gravaIVA = true;
        this.activo = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigoSKU() { return codigoSKU; }
    public void setCodigoSKU(String codigoSKU) { this.codigoSKU = codigoSKU; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String unidadMedida) { this.unidadMedida = unidadMedida; }

    public int getMesesGarantia() { return mesesGarantia; }
    public void setMesesGarantia(int mesesGarantia) { this.mesesGarantia = mesesGarantia; }

    public double getPrecioCosto() { return precioCosto; }
    public void setPrecioCosto(double precioCosto) { this.precioCosto = precioCosto; }

    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public boolean isGravaIVA() { return gravaIVA; }
    public void setGravaIVA(boolean gravaIVA) { this.gravaIVA = gravaIVA; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public boolean estaEnStockMinimo() {
        return activo && stockActual <= stockMinimo;
    }

    @Override
    public String toString() {
        return codigoSKU + " - " + nombre + " (" + marca + " " + modelo + ") | Stock: " + stockActual;
    }
}
