package es.gossan.intranet.app.util.jackson;

import java.io.IOException;
import java.text.DecimalFormat;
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

public class SerializerDeserializer {
    public static class StringDateSerializer extends JsonSerializer<Date> {

        public StringDateSerializer() {
        }

        @Override
        public void serialize(Date value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider)
                throws IOException, JsonProcessingException {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            jsonGenerator.writeString(sdf.format(value));
        }
    }

    public static class StringDateDeserializer extends JsonDeserializer<Date> {

        public StringDateDeserializer() {
        }

        @Override
        public Date deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            try {
                return sdf.parse(parser.getText());
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    public static class StringDoubleSerializer extends JsonSerializer<Double> {

        public StringDoubleSerializer() {
        }

        @Override
        public void serialize(Double value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider)
                throws IOException, JsonProcessingException {
            DecimalFormat df = new DecimalFormat("#,###,##0.00");

            jsonGenerator.writeString(df.format(value));
        }
    }

    public static class StringDoubleDeserializer extends JsonDeserializer<Double> {

        public StringDoubleDeserializer() {
        }

        @Override
        public Double deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
            DecimalFormat df = new DecimalFormat("#,###,##0.00");

            try {
                return df.parse(parser.getText()).doubleValue();
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    public static class StringLongSerializer extends JsonSerializer<Long> {

        public StringLongSerializer() {
        }

        @Override
        public void serialize(Long value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider)
                throws IOException, JsonProcessingException {
            jsonGenerator.writeString(value.toString());
        }
    }

    public static class StringLongDeserializer extends JsonDeserializer<Long> {

        public StringLongDeserializer() {
        }

        @Override
        public Long deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
            return parser.getLongValue();
        }
    }
}
