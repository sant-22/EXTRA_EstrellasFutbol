package com.santi.extraordinario.exception;

public class FutbolistaNotFoundException extends RuntimeException {

    public FutbolistaNotFoundException(Long id) {
        super("No existe un futbolista con id " + id);
    }
}