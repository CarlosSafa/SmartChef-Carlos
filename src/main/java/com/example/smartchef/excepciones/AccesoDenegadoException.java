package com.example.smartchef.excepciones;

// RN-10: el usuario no tiene permiso para cambiar ese recurso (403)
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
