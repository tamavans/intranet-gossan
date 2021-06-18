package es.gossan.intranet.app.dto;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDateDeserializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDateSerializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDoubleDeserializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringDoubleSerializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringLongDeserializer;
import es.gossan.intranet.app.util.jackson.SerializerDeserializer.StringLongSerializer;
import es.gossan.intranet.core.AESEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class FacturaRestDTO {

    @JsonSerialize(using = StringIdSerializer.class)
    @JsonDeserialize(using = StringIdDeserializer.class)
    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String numFactura;

    @JsonSerialize(using = StringDoubleSerializer.class)
    @JsonDeserialize(using = StringDoubleDeserializer.class)
    @Getter
    @Setter
    private Double total;

    @Getter
    @Setter
    private String estado;

    @JsonSerialize(using = StringDateSerializer.class)
    @JsonDeserialize(using = StringDateDeserializer.class)
    @Getter
    @Setter
    private Date fecha;

    @JsonSerialize(using = StringLongSerializer.class)
    @JsonDeserialize(using = StringLongDeserializer.class)
    @Getter
    @Setter
    private Long tipo;

    @JsonSerialize(using = StringDateMinSerializer.class)
    @JsonDeserialize(using = StringDateMinDeserializer.class)
    @Getter
    @Setter
    private Date minFecha;

    @JsonSerialize(using = StringDoubleSerializer.class)
    @JsonDeserialize(using = StringDoubleDeserializer.class)
    @Getter
    @Setter
    private Double impuesto;

    @Getter
    @Setter
    private Integer indEstado;

    @Getter
    @Setter
    private Long incidencia;

    @Getter
    @Setter
    private List<FacturaConceptoRestDTO> conceptos;

    @Getter
    @Setter
    private PayDTO datosPago;

    public static class StringDateMinSerializer extends JsonSerializer<Date> {

        public StringDateMinSerializer() {
        }

        @Override
        public void serialize(Date value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider)
                throws IOException, JsonProcessingException {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM");

            jsonGenerator.writeString(sdf.format(value));
        }
    }

    public static class StringDateMinDeserializer extends JsonDeserializer<Date> {

        public StringDateMinDeserializer() {
        }

        @Override
        public Date deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM");

            try {
                return sdf.parse(parser.getText());
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    public static class StringIdSerializer extends JsonSerializer<Long> {

        public StringIdSerializer() {
        }

        @Override
        public void serialize(Long value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider)
                throws IOException, JsonProcessingException {
            DecimalFormat parseID = new DecimalFormat("0000000000000000");

            try {
                jsonGenerator.writeString(AESEnum.instance.encode(parseID.format(value)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static class StringIdDeserializer extends JsonDeserializer<Long> {

        public StringIdDeserializer() {
        }

        @Override
        public Long deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
            DecimalFormat parseID = new DecimalFormat("0000000000000000");

            try {
                return parseID.parse(AESEnum.instance.encode(parser.getText())).longValue();
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }
}
