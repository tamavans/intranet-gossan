package es.gossan.intranet.it.data.re;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.intranet.it.data.AdapterBeGossanRestService;
import es.gossan.intranet.it.data.exception.DataErrorException;

@Service("reportingREBeGossanService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ReportingREBeGossanService extends AdapterBeGossanRestService<BasicDTO> {

    /**
     * 
     */
    private static final long serialVersionUID = 975329555756499930L;

    public ReportingREBeGossanService() {
        super(BEURI.RE.CONTROLLER_RE_REPORTING, BasicDTO.class, BasicDTO[].class);
    }

    public StreamDTO generarInforme(ReportingDTO dto) throws DataErrorException {
        try {
            StreamDTO stream = null;

            String urlRequest = new StringBuilder(super.getUrlService()).append("/generarInforme").toString();

            ResponseEntity<StreamDTO> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.POST,
                    new HttpEntity<ReportingDTO>(dto, httpHeaders()), StreamDTO.class);

            if (responseEntity.getBody() != null) {
                stream = responseEntity.getBody();
            }

            return stream;
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }
}
