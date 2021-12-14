package es.gossan.intranet.app.controller.clients.emagina;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.clients.emagina.InfoContratacion;
import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.it.data.clients.EmaginaBeGossanService;
import es.gossan.intranet.it.data.exception.DataErrorException;
import es.gossan.intranet.it.data.exception.DataRuleException;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FinDeSemanaContrataDia {

    private static Logger LOGGER = LogManager.getLogger(FinDeSemanaContrataDia.class);

    @Autowired
    private EmaginaBeGossanService emaginaBeGossanService;

    @RequestMapping(value = "/fin-de-semana-contrata-dia", method = RequestMethod.POST)
    public GenericResponseRestDTO finDeSemanaContrataDia(@RequestBody InfoContratacion infoContratacion) {
        try {
            GenericResponseRestDTO genericResponseRest = new GenericResponseRestDTO();

            try {
                if (!infoContratacion.getContrato().getCodCliente().equals(Context.app.getUser().getCodCliente())) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "El cliente del contrato no coincide con el identificado");
                }

                emaginaBeGossanService.finDeSemanaContratacionServicioDiario(infoContratacion);
                genericResponseRest.setError(false);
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
