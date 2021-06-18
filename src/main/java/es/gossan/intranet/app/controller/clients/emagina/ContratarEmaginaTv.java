package es.gossan.intranet.app.controller.clients.emagina;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.it.data.clients.EmaginaBeGossanService;
import es.gossan.intranet.it.data.exception.DataErrorException;
import es.gossan.intranet.it.data.exception.DataRuleException;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ContratarEmaginaTv {

    private static Logger LOGGER = LogManager.getLogger(ContratarEmaginaTv.class);

    @Autowired
    private EmaginaBeGossanService emaginaBeGossanService;

    @RequestMapping(value = "/contratar_emagina_tv", method = RequestMethod.POST)
    public GenericResponseRestDTO contratarEmaginaTv() {
        try {
            GenericResponseRestDTO genericResponseRest = new GenericResponseRestDTO();

            try {
                emaginaBeGossanService.tvUpInstalacion(Context.app.getUser().getCodCliente());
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
