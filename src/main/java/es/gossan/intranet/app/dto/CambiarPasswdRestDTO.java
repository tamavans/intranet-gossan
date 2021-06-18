package es.gossan.intranet.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class CambiarPasswdRestDTO {

    @JsonProperty("PASSWD")
    @Getter
    @Setter
    private String passwd;

    @JsonProperty("PASSWD_OLD")
    @Getter
    @Setter
    private String passwdOld;
}
