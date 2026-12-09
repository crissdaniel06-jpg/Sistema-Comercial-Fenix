package com.fenix.dp;

public class Pago {
    private int id;
    private int facturaId;
    private String fechaPago;
    private String formaPago; // EFECTIVO, TRANSFERENCIA, TARJETA_CREDITO, TARJETA_DEBITO
    private double monto;
    private String referencia;

    public Pago() {}

    public Pago(int facturaId, String fechaPago, String formaPago, double monto, String referencia) {
        this.facturaId = facturaId;
        this.fechaPago = fechaPago;
        this.formaPago = formaPago;
        this.monto = monto;
        this.referencia = referencia;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFacturaId() { return facturaId; }
    public void setFacturaId(int facturaId) { this.facturaId = facturaId; }

    public String getFechaPago() { return fechaPago; }
    public void setFechaPago(String fechaPago) { this.fechaPago = fechaPago; }

    public String getFormaPago() { return formaPago; }
    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
}
