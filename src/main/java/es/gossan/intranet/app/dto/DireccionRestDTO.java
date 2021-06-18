package es.gossan.intranet.app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class DireccionRestDTO {

    @Getter
    @Setter
    private String calle;

    @Getter
    @Setter
    private String localidad;

    @Getter
    @Setter
    private String codigoPostal;

    @Getter
    @Setter
    private String provincia;

    @Getter
    @Setter
    private String pais;
}
