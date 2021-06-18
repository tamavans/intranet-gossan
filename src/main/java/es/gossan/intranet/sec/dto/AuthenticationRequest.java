package es.gossan.intranet.sec.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequest implements Serializable {

    private static final long serialVersionUID = -8445943548965154778L;

    @Getter
    @Setter
    private String user;

    @Getter
    @Setter
    private String passwd;

    @Getter
    @Setter
    private String lang;
}
