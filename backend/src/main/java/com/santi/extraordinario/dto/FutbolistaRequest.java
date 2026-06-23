package com.santi.extraordinario.dto;

public record FutbolistaRequest(
        String nombre,
        String nacionalidad,
        Integer edad,
        Integer goles,
        String equipos) {
}