package com.zonapintada.zona_pintada.dto;

import com.zonapintada.zona_pintada.enums.ModoPuntajeLiga;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CrearLigaPrivadaRequest {

    @NotBlank(message = "El nombre de la liga es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    private String nombre;

    @NotNull(message = "El modo de puntaje es obligatorio.")
    private ModoPuntajeLiga modoPuntaje;

    private Integer semanaFinId;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public ModoPuntajeLiga getModoPuntaje() {
        return modoPuntaje;
    }

    public void setModoPuntaje(ModoPuntajeLiga modoPuntaje) {
        this.modoPuntaje = modoPuntaje;
    }

    public Integer getSemanaFinId() {
        return semanaFinId;
    }

    public void setSemanaFinId(Integer semanaFinId) {
        this.semanaFinId = semanaFinId;
    }
}