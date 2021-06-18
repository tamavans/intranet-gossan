package es.gossan.intranet.app.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

public class PaqueteRestDTO {

    @JsonIgnore
    @Getter
    @Setter
    private Long codCliente;

    @Getter
    @Setter
    private Long codAbonado;

    @Getter
    @Setter
    private String txtAbonado;

    @Getter
    @Setter
    private String nombre;

    @Getter
    @Setter
    private List<String> servicios;

    @Getter
    @Setter
    private DireccionRestDTO direccion;

    @Getter
    @Setter
    private Double precio;

    @Getter
    @Setter
    private boolean enableSuspension;

    @Getter
    @Setter
    private List<SuspensionRestDTO> suspensionesDTO;

    @JsonIgnore
    @Getter
    @Setter
    private String txtPlanTarifario;

    public PaqueteRestDTO() {
        this.servicios = new ArrayList<>();
        this.suspensionesDTO = new ArrayList<>();
    }
}
