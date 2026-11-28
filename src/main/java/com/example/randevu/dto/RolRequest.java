package com.example.randevu.dto;

import com.example.randevu.enums.Rol;
import jakarta.validation.constraints.NotNull;

public record RolRequest(

        @NotNull(message = "Rol boş olamaz.") Rol rol) {
}
