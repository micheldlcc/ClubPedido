package com.proyecto.samsclub.exception;

public class ReglaNegocioException extends RuntimeException {
    private final int estado;
    private final String error;
    public ReglaNegocioException(int estado, String error, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.error = error;
    }
    public int getEstado() { return estado; }
    public String getError() { return error; }
}
