package com.santi.extraordinario.dto;

public record FutbolistaResponse(
        Long id,
        String nombre,
        String nacionalidad,
        Integer edad,
        Integer goles,
        String equipos,
        String ownerUsername) {
}