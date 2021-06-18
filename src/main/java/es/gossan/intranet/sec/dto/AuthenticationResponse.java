package es.gossan.intranet.sec.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class AuthenticationResponse implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3124389956332020740L;

    @Getter
    private final String tokenid;

    @Getter
    private final Boolean menullamadas;
}
