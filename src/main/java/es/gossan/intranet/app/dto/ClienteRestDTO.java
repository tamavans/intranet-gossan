package es.gossan.intranet.app.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

public class ClienteRestDTO {

    @JsonIgnore
    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private String dni;

    @Getter
    @Setter
    private String telefonos;

    @Getter
    @Setter
    private String mail;

    @Getter
    @Setter
    private String datosBancarios;

    @Getter
    @Setter
    private DireccionRestDTO direccionFacturacion;

    @Getter
    @Setter
    private List<PaqueteRestDTO> paquetes;

    @Getter
    @Setter
    private List<PaqueteRestDTO> lineas;

    @Getter
    @Setter
    private Boolean promoTV;

    @Getter
    @Setter
    private Boolean puedeAsociarTarjeta;

    @Getter
    @Setter
    private Boolean puedeModificarTarjeta;

    @Getter
    @Setter
    private Boolean puedeDesvincularTarjeta;

    public ClienteRestDTO() {
        this.paquetes = new ArrayList<>();
        this.lineas = new ArrayList<>();
    }
}
