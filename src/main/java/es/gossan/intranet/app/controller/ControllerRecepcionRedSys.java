package es.gossan.intranet.app.controller;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.app.util.Constantes;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.it.data.clients.EmaginaBeGossanService;
import es.gossan.intranet.it.data.co.PasarelaPagoCOBeGossanService;
import es.gossan.intranet.it.data.exception.DataErrorException;
import es.gossan.intranet.it.data.exception.DataRuleException;
import es.gossan.intranet.sec.service.ConfigureNoAuthConnection;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerRecepcionRedSys {

    private static Logger LOGGER = LogManager.getLogger(ControllerRecepcionRedSys.class);

    @Autowired
    @Lazy
    private ParamGSService paramGSService;

    @Autowired
    @Lazy
    private PasarelaPagoCOBeGossanService pasarelaPagoCOBeGossanService;

    @Autowired
    @Lazy
    private EmaginaBeGossanService emaginaBeGossanService;

    @Autowired
    private ConfigureNoAuthConnection configureNoAuthConnection;

    @RequestMapping(value = "/recepcion_rs/{jdbc}", method = RequestMethod.POST)
    public void RecepcionRs(@PathVariable String jdbc, @RequestParam(name = "Ds_SignatureVersion") String signatureVersion,
            @RequestParam(name = "Ds_MerchantParameters") String merchantParameters, @RequestParam(name = "Ds_Signature") String signature) {
        try {
            ParamGSDTO paramGS = null;
            RedSysResponseDTO redSysResponse = null;

            // Dado que tenemos el jdbc como un parámetro del path, como nombre del cliente paso el de sistema
            configureNoAuthConnection.configure(Constantes.CLIENT_NAME_SYSTEM);

            validaciones(signatureVersion, merchantParameters, signature);

            redSysResponse = new RedSysResponseDTO();
            redSysResponse.setParams(merchantParameters);
            redSysResponse.setSignature(signature);

            // Emagina tiene su propio tratamiento
            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_PAY);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                emaginaBeGossanService.processPaySign(redSysResponse);
            } else {
                pasarelaPagoCOBeGossanService.processPaySign(redSysResponse);
            }
        } catch (BusinessException | DataRuleException | DataErrorException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void validaciones(String signatureVersion, String merchantParameters, String signature) throws BusinessException {
        if (StringUtils.isBlank(signature) || StringUtils.isBlank(merchantParameters)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos o contiene valores no válidos");
        }
    }
}
