package es.gossan.intranet.app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class PeriodoRestDTO {

    @Getter
    @Setter
    private Long codPeriodo;

    @Getter
    @Setter
    private String rango;
}
