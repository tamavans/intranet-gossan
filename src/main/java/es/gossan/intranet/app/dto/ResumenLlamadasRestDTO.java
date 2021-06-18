package es.gossan.intranet.app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class ResumenLlamadasRestDTO {

    @Getter
    @Setter
    private String destino;

    @Getter
    @Setter
    private String tarifa;

    @Getter
    @Setter
    private Long numLlamadas; // numero de llamadas, conexiones...

    @Getter
    @Setter
    private String duracion;

    @Getter
    @Setter
    private Double importe;
}
