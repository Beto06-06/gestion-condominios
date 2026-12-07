package com.incondo.domain;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AltaCondominio {

    @Valid
    private Condominio condominio = new Condominio();

    @Valid
    private Persona administrador = new Persona();
}
