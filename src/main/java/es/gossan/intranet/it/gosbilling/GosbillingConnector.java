package es.gossan.intranet.it.gosbilling;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@Component("gosbillingConnector")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class GosbillingConnector {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ParamGSService paramGSService;

    public GosbillingConnector() {
    }

    // Devuelve verdade si el envío ha realizado con exito
    public boolean recPass(ClienteCCDTO clienteCC) throws BusinessException, RuleException {
        ParamGSDTO paramGS = null;
        String urlRequest = null;

        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_ULR_GOSBILLING_RECUPERAR_PASSWORD);
        if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
            throw new RuleException("Falta parámetro " + FinalParamGSEnum.REST_WCLIENTES_ULR_GOSBILLING_RECUPERAR_PASSWORD.getKey());
        }

        // La URL almacenada tendrá este formato https://localhost:8083/gosbilling/mail/rec_pass.xhtml?perfil=DEFAULT&c=
        // Sólo le contatenamos el código del cliente
        urlRequest = new StringBuffer().append(paramGS.getValor()).append(clienteCC.getId()).toString();

        ResponseEntity<String> responseEntity = restTemplate.exchange(urlRequest, HttpMethod.GET, null, String.class);

        return StringUtils.contains(responseEntity.getBody(), "[OK]");
    }
}
