package es.gossan.intranet.app.controller.clients.emagina;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.ClienteCCService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.it.data.clients.EmaginaBeGossanService;
import es.gossan.intranet.it.data.exception.DataErrorException;
import es.gossan.intranet.it.data.exception.DataRuleException;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ContratarEmaginaTvNadal21 {

    private static Logger LOGGER = LogManager.getLogger(ContratarEmaginaTvNadal21.class);

    @Autowired
    private EmaginaBeGossanService emaginaBeGossanService;
    @Autowired
    private ParamGSService paramGSService;
    @Autowired
    private AbonadosCCService abonadosCCService;
    @Autowired
    private ClienteCCService clienteCCService;

    @RequestMapping(value = "/contratar_emagina_nadal_21", method = RequestMethod.POST)
    public GenericResponseRestDTO contratarEmaginaTvNadal21() {
        try {
            GenericResponseRestDTO genericResponseRest = new GenericResponseRestDTO();

            try {
                ParamGSDTO paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_PROMO_TV_NADAL_21);
                if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                    AbonadosCCDTO abonadoCC = new AbonadosCCDTO();
                    abonadoCC.setCliente(clienteCCService.findById(new ClienteCCDTO(Context.app.getUser().getCodCliente())));

                    if (abonadosCCService.emaginaPromoTvNadal21(abonadoCC) > 0) {
                        emaginaBeGossanService.contratarEmaginaTvNadal21(Context.app.getUser().getCodCliente());
                        genericResponseRest.setError(false);
                    } else {
                        genericResponseRest.setError(true);
                        genericResponseRest.addMsg(
                                UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_EMAGINA_CONTRATACINO_TV_ERR));
                    }
                }
            } catch (DataRuleException | DataErrorException e) {
                genericResponseRest.setError(true);
                genericResponseRest
                        .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_EMAGINA_CONTRATACINO_TV_ERR));
            }

            return genericResponseRest;
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
