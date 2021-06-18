package es.gossan.intranet.app.dto;

import java.util.Date;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class PenalizacionAbonadoRestDTO {

    @Getter
    @Setter
    private Long codAbonado;

    @Getter
    @Setter
    private Date fecDesde;

    @Getter
    @Setter
    private Integer duracion;

    @Getter
    @Setter
    private Integer tipo;
}
