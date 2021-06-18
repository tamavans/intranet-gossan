package es.gossan.intranet.app.lang;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import org.apache.commons.lang3.StringUtils;

public enum UtilsMessageEnum {
    lang;

    private final String MESSAGE_FILE = "es.gossan.intranet.lang.messages";
    private final Map<String, ResourceBundle> locales = new HashMap<>();

    private UtilsMessageEnum() {
        locales.put("ES", ResourceBundle.getBundle(MESSAGE_FILE, Locale.forLanguageTag("ES")));
        locales.put("EN", ResourceBundle.getBundle(MESSAGE_FILE, Locale.UK));
        locales.put("CA", ResourceBundle.getBundle(MESSAGE_FILE, new Locale("ca", "ES")));
    }

    public String getMessage(String locale, String key) {
        if (StringUtils.isBlank(locale))
            locale = "ES";
        if (!StringUtils.isBlank(key) && locales.containsKey(locale)) {
            return locales.get(locale).getString(key);
        } else {
            return null;
        }
    }

    /**
     * Messages. Devuelve el valor de la clave. Usa el locale de la vista actual.
     * 
     * Formatea el texto del properties con los parametros informados.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getMessage(String locale, String key, String... params) {
        return MessageFormat.format(getMessage(locale, key), (Object[]) params);
    }

}
