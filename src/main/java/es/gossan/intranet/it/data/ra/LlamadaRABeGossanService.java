package es.gossan.intranet.it.data.ra;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.intranet.it.data.AdapterBeGossanRestService;
import es.gossan.intranet.it.data.exception.DataErrorException;

@Service("llamadaRABeGossanService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class LlamadaRABeGossanService extends AdapterBeGossanRestService<LlamadaRADTO> {

    /**
     * 
     */
    private static final long serialVersionUID = -7240732804012452269L;

    public LlamadaRABeGossanService() {
        super(BEURI.RA.CONTROLLER_RA_LLAMADAS, LlamadaRADTO.class, LlamadaRADTO[].class);
    }

    public List<LlamadaRADTO> legacy(LlamadaRADTO dto) throws DataErrorException {
        try {
            List<LlamadaRADTO> listLlamadaRA = null;

            String urlRequest = new StringBuilder(super.getUrlService()).append("/legacy/").append(dto.getCodCliente()).append("/")
                    .append(dto.getCodAbonado()).append("/").append(dto.getCodPeriodo()).toString();

            ResponseEntity<LlamadaRADTO[]> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.GET, new HttpEntity<Object>(httpHeaders()),
                    LlamadaRADTO[].class);

            if (responseEntity.getBody() != null) {
                listLlamadaRA = Arrays.asList(responseEntity.getBody());
            }

            return listLlamadaRA;
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }
}
