package com.incondo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.*;
import lombok.*;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tipo_filial")
public class TipoFilial implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_filial")
    private Integer idTipoFilial;

    @ManyToOne
    @JoinColumn(name = "id_condominio", nullable = false)
    private Condominio condominio;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 80, message = "{validacion.longitud}")
    private String nombre;

    @Size(max = 80, message = "{validacion.longitud}")
    @Column(name = "nombre_en")
    private String nombreEn;

    public String nombrePara(String idioma) {
        if ("en".equals(idioma) && nombreEn != null && !nombreEn.isBlank()) {
            return nombreEn;
        }
        return nombre;
    }
}
