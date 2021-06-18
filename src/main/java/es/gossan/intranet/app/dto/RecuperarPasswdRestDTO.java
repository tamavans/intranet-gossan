package es.gossan.intranet.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class RecuperarPasswdRestDTO {

    @JsonProperty("DNI")
    @Getter
    @Setter
    private String dni;

    @JsonProperty("MAIL")
    @Getter
    @Setter
    private String mail;

    @JsonProperty("CCC")
    @Getter
    @Setter
    private String ccc;

    @JsonProperty("_LANG")
    @Getter
    @Setter
    private String lang;

    @JsonProperty("IMPORTE")
    @Getter
    @Setter
    private Double importe;

    @JsonProperty("NUM_FACTURA")
    @Getter
    @Setter
    private String numFactura;

    @JsonProperty("TELEFONO")
    @Getter
    @Setter
    private String telefono;
}
