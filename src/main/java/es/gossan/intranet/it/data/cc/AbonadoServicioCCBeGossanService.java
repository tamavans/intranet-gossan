package es.gossan.intranet.it.data.cc;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.intranet.it.data.AdapterBeGossanRestService;
import es.gossan.intranet.it.data.exception.DataErrorException;

@Service("abonadoServicioCCBeGossanService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadoServicioCCBeGossanService extends AdapterBeGossanRestService<AbonadoServicioCCDTO> {

    /**
     * 
     */
    private static final long serialVersionUID = -6279260709098383734L;

    public AbonadoServicioCCBeGossanService() {
        super(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO, AbonadoServicioCCDTO.class, AbonadoServicioCCDTO[].class);
    }

    public void altaSuspencion(AbonadoServicioCCDTO dto) throws DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/suspension").toString();

            restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<AbonadoServicioCCDTO>(dto, httpHeaders()), Void.class);
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }
}
