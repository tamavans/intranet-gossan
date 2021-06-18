package es.gossan.intranet.app.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDoubleDeserializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDoubleSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class FacturaConceptoRestDTO {

    @Getter
    @Setter
    private String nombre;

    @JsonSerialize(using = StringDoubleSerializer.class)
    @JsonDeserialize(using = StringDoubleDeserializer.class)
    @Getter
    @Setter
    private Double cantidad;

    @JsonSerialize(using = StringDoubleSerializer.class)
    @JsonDeserialize(using = StringDoubleDeserializer.class)
    @Getter
    @Setter
    private Double importe;

}
