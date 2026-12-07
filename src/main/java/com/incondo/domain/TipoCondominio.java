package com.incondo.domain;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "tipo_condominio")
public class TipoCondominio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_condominio")
    private Integer idTipoCondominio;

    private String nombre;

    @Column(name = "nombre_en")
    private String nombreEn;
}
