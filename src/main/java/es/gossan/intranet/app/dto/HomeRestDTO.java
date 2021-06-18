package es.gossan.intranet.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

public class HomeRestDTO {

    @JsonProperty("fin-de-semana")
    @Getter
    @Setter
    private Boolean finDeSemana;

    public HomeRestDTO() {
        this.finDeSemana = false;
    }
}
