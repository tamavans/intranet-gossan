package es.gossan.intranet.app.dto;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class TelefonoRestDTO {

    private static final String PATTERN_FEC_BAJA = "yyyy-MM-dd";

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
    @JsonSerialize(using = FecBajaSerializer.class)
    @JsonDeserialize(using = FecBajaDeserializer.class)
    private Date fecBaja;

    private static class FecBajaSerializer extends JsonSerializer<Date> {

        @Override
        public void serialize(Date value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
            SimpleDateFormat sdf = new SimpleDateFormat(PATTERN_FEC_BAJA);

            jsonGenerator.writeString(sdf.format(value));
        }
    }

    private static class FecBajaDeserializer extends JsonDeserializer<Date> {

        @Override
        public Date deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
            SimpleDateFormat sdf = new SimpleDateFormat(PATTERN_FEC_BAJA);

            try {
                return sdf.parse(parser.getText());
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }
}
