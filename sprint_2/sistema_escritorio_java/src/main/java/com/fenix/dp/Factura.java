package com.fenix.dp;

import java.util.ArrayList;
import java.util.List;

public class Factura {
    private int id;
    private String numeroSecuencial;
    private int ventaId;
    private String numeroVenta;
    private int clienteId;
    private String clienteIdentificacion;
    private String clienteNombre;
    private String clienteDireccion;
    private String clienteTelefono;
    private String clienteCorreo;
    private int usuarioId;
    private String usuarioNombre;
    private String fechaEmision;
    private double subtotalGravado;
    private double subtotalCero;
    private double descuentoTotal;
    private double ivaPorcentaje;
    private double iva;
    private double total;
    private double totalPagado;
    private String estado; // EMITIDA, PAGADA, ANULADA
    private String motivoAnulacion;
    private List<DetalleVenta> detalles = new ArrayList<>();
    private List<Pago> pagos = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNumeroSecuencial() { return numeroSecuencial; }
    public void setNumeroSecuencial(String numeroSecuencial) { this.numeroSecuencial = numeroSecuencial; }

    public int getVentaId() { return ventaId; }
    public void setVentaId(int ventaId) { this.ventaId = ventaId; }

    public String getNumeroVenta() { return numeroVenta; }
    public void setNumeroVenta(String numeroVenta) { this.numeroVenta = numeroVenta; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public String getClienteIdentificacion() { return clienteIdentificacion; }
    public void setClienteIdentificacion(String clienteIdentificacion) { this.clienteIdentificacion = clienteIdentificacion; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteDireccion() { return clienteDireccion; }
    public void setClienteDireccion(String clienteDireccion) { this.clienteDireccion = clienteDireccion; }

    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }

    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String clienteCorreo) { this.clienteCorreo = clienteCorreo; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public String getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(String fechaEmision) { this.fechaEmision = fechaEmision; }

    public double getSubtotalGravado() { return subtotalGravado; }
    public void setSubtotalGravado(double subtotalGravado) { this.subtotalGravado = subtotalGravado; }

    public double getSubtotalCero() { return subtotalCero; }
    public void setSubtotalCero(double subtotalCero) { this.subtotalCero = subtotalCero; }

    public double getDescuentoTotal() { return descuentoTotal; }
    public void setDescuentoTotal(double descuentoTotal) { this.descuentoTotal = descuentoTotal; }

    public double getIvaPorcentaje() { return ivaPorcentaje; }
    public void setIvaPorcentaje(double ivaPorcentaje) { this.ivaPorcentaje = ivaPorcentaje; }

    public double getIva() { return iva; }
    public void setIva(double iva) { this.iva = iva; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getTotalPagado() { return totalPagado; }
    public void setTotalPagado(double totalPagado) { this.totalPagado = totalPagado; }

    public double getSaldoPendiente() {
        double saldo = Math.round((total - totalPagado) * 100.0) / 100.0;
        return Math.max(0.0, saldo);
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMotivoAnulacion() { return motivoAnulacion; }
    public void setMotivoAnulacion(String motivoAnulacion) { this.motivoAnulacion = motivoAnulacion; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }

    public List<Pago> getPagos() { return pagos; }
    public void setPagos(List<Pago> pagos) { this.pagos = pagos; }
}
