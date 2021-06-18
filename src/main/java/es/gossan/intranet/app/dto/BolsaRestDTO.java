package es.gossan.intranet.app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class BolsaRestDTO {

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private Double total; // Minutos o MB

    @Getter
    @Setter
    private Double consumido; // Minutos o MB

    @Getter
    @Setter
    private Boolean compartida = Boolean.FALSE;

    @Getter
    @Setter
    private Integer indTipo = 0; // 0 llamadas, 1 datos;
}
