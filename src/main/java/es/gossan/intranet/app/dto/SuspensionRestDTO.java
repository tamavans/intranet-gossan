package es.gossan.intranet.app.dto;

import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDateDeserializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDateSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class SuspensionRestDTO {

    @Getter
    @Setter
    private Long codAbonado;

    @Getter
    @Setter
    @JsonSerialize(using = StringDateSerializer.class)
    @JsonDeserialize(using = StringDateDeserializer.class)
    private Date fechaInicio;

    @Getter
    @Setter
    @JsonSerialize(using = StringDateSerializer.class)
    @JsonDeserialize(using = StringDateDeserializer.class)
    private Date fechaFin;

    @Getter
    @Setter
    private boolean activa;
}
