package com.zonapintada.zona_pintada.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UnirseLigaPrivadaRequest {

    @NotBlank(message = "El código de invitación es obligatorio.")
    @Size(max = 12, message = "El código de invitación no es válido.")
    private String codigoInvitacion;

    public String getCodigoInvitacion() {
        return codigoInvitacion;
    }

    public void setCodigoInvitacion(String codigoInvitacion) {
        this.codigoInvitacion = codigoInvitacion;
    }
}