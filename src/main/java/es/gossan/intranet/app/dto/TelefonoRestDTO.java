package es.gossan.intranet.app.dto;

import java.util.Date;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class TelefonoRestDTO {

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String telefono;

    @Getter
    @Setter
    private String tarifa;

    @Getter
    @Setter
    private Date fecBaja;
}
