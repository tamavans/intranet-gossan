package es.gossan.intranet.config.sec;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
public class FixedTokenConfig implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -1185819084668541516L;

    @Getter
    @Setter
    private String token;

    @Getter
    @Setter
    private List<String> listIpWhite;
}