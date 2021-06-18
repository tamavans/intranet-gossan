package es.gossan.intranet.app.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

public class LlamadasRestDTO {

    @Getter
    @Setter
    private List<ResumenLlamadasRestDTO> resumen;

    @Getter
    @Setter
    private List<DetalleLlamadasRestDTO> detalle;

    @Getter
    @Setter
    private List<BolsaRestDTO> bolsa;

    @Getter
    @Setter
    private PaqueteRestDTO paquete;

    public LlamadasRestDTO() {
        this.resumen = new ArrayList<>();
        this.detalle = new ArrayList<>();
        this.bolsa = new ArrayList<>();
    }
}
