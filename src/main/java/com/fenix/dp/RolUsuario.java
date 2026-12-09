package com.fenix.dp;

public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    BODEGUERO("Bodeguero"),
    COMPRADOR("Comprador"),
    FACTURADOR("Facturador");

    private final String etiqueta;

    RolUsuario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
