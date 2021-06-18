package es.gossan.intranet.app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class PromocionesRestDTO {

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String url;

    @Getter
    @Setter
    private String img;

    @Getter
    @Setter
    private String description;

    public PromocionesRestDTO(String url, String img) {
        this.url = url;
        this.img = img;
    }
}
