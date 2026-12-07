package com.incondo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "condominio")
public class Condominio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_condominio")
    private Integer idCondominio;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 120, message = "{validacion.longitud}")
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "id_tipo_condominio")
    private TipoCondominio tipoCondominio;

    private boolean activo = true;
}
