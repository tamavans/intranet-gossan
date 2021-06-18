package es.gossan.intranet.it.data.co;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.intranet.it.data.AdapterBeGossanRestService;
import es.gossan.intranet.it.data.exception.DataErrorException;

@Service("pasarelaPagoCOBeGossanService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class PasarelaPagoCOBeGossanService extends AdapterBeGossanRestService<BasicDTO> {

    /**
     * 
     */
    private static final long serialVersionUID = 8460754008681064392L;

    public PasarelaPagoCOBeGossanService() {
        super(BEURI.CO.CONTROLLER_CO_PASARELA_PAGO, BasicDTO.class, BasicDTO[].class);
    }

    public PayDTO genPaySign(FacturaBIDTO dto) throws DataErrorException {
        try {
            PayDTO pay = null;

            String urlRequest = new StringBuilder(super.getUrlService()).append("/gen-pay-sign/").append(dto.getId()).toString();

            ResponseEntity<PayDTO> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.GET, new HttpEntity<Object>(httpHeaders()),
                    PayDTO.class);

            if (responseEntity.getBody() != null) {
                pay = responseEntity.getBody();
            }

            return pay;
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }

    public PayDTO genPaySignBizum(FacturaBIDTO dto) throws DataErrorException {
        try {
            PayDTO pay = null;

            String urlRequest = new StringBuilder(super.getUrlService()).append("/gen-pay-sign-bizum/").append(dto.getId()).toString();

            ResponseEntity<PayDTO> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.GET, new HttpEntity<Object>(httpHeaders()),
                    PayDTO.class);

            if (responseEntity.getBody() != null) {
                pay = responseEntity.getBody();
            }

            return pay;
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }

    public void processPaySign(RedSysResponseDTO dto) {
        String urlRequest = new StringBuilder(super.getUrlService()).append("/process-pay-sign").toString();

        restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<RedSysResponseDTO>(dto, httpHeaders()), Void.class);
    }

    public PayDTO genCreateReferenceWithSign(ClienteCCDTO dto) throws DataErrorException {
        try {
            PayDTO pay = null;

            String urlRequest = new StringBuilder(super.getUrlService()).append("/gen-create-reference-sign/").append(dto.getId()).toString();

            ResponseEntity<PayDTO> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.GET, new HttpEntity<Object>(httpHeaders()),
                    PayDTO.class);

            if (responseEntity.getBody() != null) {
                pay = responseEntity.getBody();
            }

            return pay;
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }

    public void deleteReference(ClienteCCDTO dto) {
        String urlRequest = new StringBuilder(super.getUrlService()).append("/delete-reference/").append(dto.getId()).toString();

        restTemplate.exchange(urlRequest, HttpMethod.DELETE, new HttpEntity<>(httpHeaders()), Void.class);
    }
}
