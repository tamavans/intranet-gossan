package es.gossan.intranet.app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class DetalleLlamadasRestDTO {

    @Getter
    @Setter
    private String numDestino;

    @Getter
    @Setter
    private String destino;

    @Getter
    @Setter
    private String fecha;

    @Getter
    @Setter
    private String duracionLlamada;

    @Getter
    @Setter
    private String tarifa;

    @Getter
    @Setter
    private Double importe;
}
