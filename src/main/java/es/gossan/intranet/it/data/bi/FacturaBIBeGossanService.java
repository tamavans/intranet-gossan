package es.gossan.intranet.it.data.bi;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.intranet.it.data.AdapterBeGossanRestService;
import es.gossan.intranet.it.data.exception.DataErrorException;

@Service("facturaBIBeGossanService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FacturaBIBeGossanService extends AdapterBeGossanRestService<FacturaBIDTO> {

    /**
     * 
     */
    private static final long serialVersionUID = 2296395984665187930L;

    public FacturaBIBeGossanService() {
        super(BEURI.BI.CONTROLLER_BI_FACTURA, FacturaBIDTO.class, FacturaBIDTO[].class);
    }

    public byte[] imprimeFactura(FacturaBIDTO dto) throws DataErrorException {
        try {
            byte[] pdf = null;

            String urlRequest = new StringBuilder(super.getUrlService()).append("/imprime-factura/").append(dto.getId()).append("/")
                    .append(OrigenPeticionEnum.AREA_CLIENTE.getValor()).toString();

            ResponseEntity<byte[]> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.POST, new HttpEntity<Object>(httpHeaders()),
                    byte[].class);

            if (responseEntity.getBody() != null) {
                pdf = responseEntity.getBody();
            }

            return pdf;
        } catch (Exception ex) {
            throw new DataErrorException(ex);
        }
    }
}
