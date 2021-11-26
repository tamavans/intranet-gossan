package es.gossan.intranet.it.data.clients;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.clients.emagina.InfoContratacion;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.intranet.core.exceptions.RuleIOException;
import es.gossan.intranet.it.data.AdapterBeGossanRestService;
import es.gossan.intranet.it.data.exception.DataErrorException;
import es.gossan.intranet.it.data.exception.DataRuleException;

@Service("emaginaBeGossanService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class EmaginaBeGossanService extends AdapterBeGossanRestService<BasicDTO> {

    /**
     * 
     */
    private static final long serialVersionUID = -936585071812385090L;

    public EmaginaBeGossanService() {
        super(BEURI.GOSCLI.CONTROLLER_EMAGINA, BasicDTO.class, BasicDTO[].class);
    }

    public PayDTO genPaySign(FacturaBIDTO dto) throws DataRuleException, DataErrorException {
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
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }

    public void processPaySign(RedSysResponseDTO dto) throws DataRuleException, DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/process-pay-sign").toString();

            restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<RedSysResponseDTO>(dto, httpHeaders()), Void.class);
        } catch (Exception ex) {
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }

    public void tvUpInstalacion(Long codCliente) throws DataRuleException, DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/tv-up/instalacion/").append(codCliente).toString();

            restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<Object>(httpHeaders()), Void.class);
        } catch (Exception ex) {
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }

    public List<InfoContratacion> finDeSemanaInformacionPaquete(Long codCliente) throws DataRuleException, DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/fin-de-semana/informacion-paquete/").append(codCliente).toString();

            ResponseEntity<InfoContratacion[]> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.GET,
                    new HttpEntity<Object>(httpHeaders()), InfoContratacion[].class);

            if (responseEntity.getBody() != null) {
                return Arrays.asList(responseEntity.getBody());
            }

            return null;
        } catch (Exception ex) {
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }

    public void finDeSemanaContratacionServicioDiario(InfoContratacion infoContratacion) throws DataRuleException, DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/fin-de-semana/contratacion-servicio-diario").toString();

            restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<InfoContratacion>(infoContratacion, httpHeaders()), Void.class);
        } catch (Exception ex) {
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }

    public void finDeSemanaAnularContratacionServicioDiario(InfoContratacion infoContratacion) throws DataRuleException, DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/fin-de-semana/anular-contratacion-servicio-diario").toString();

            restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<InfoContratacion>(infoContratacion, httpHeaders()), Void.class);
        } catch (Exception ex) {
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }

    public void contratarEmaginaTvNadal21(Long codCliente) throws DataRuleException, DataErrorException {
        try {
            String urlRequest = new StringBuilder(super.getUrlService()).append("/tv-up/contratar-emagina-tv-nadal-21/").append(codCliente)
                    .toString();

            restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<Object>(httpHeaders()), Void.class);
        } catch (Exception ex) {
            if (ex.getCause() instanceof RuleIOException)
                throw new DataRuleException(ex.getMessage());
            throw new DataErrorException(ex);
        }
    }
}
