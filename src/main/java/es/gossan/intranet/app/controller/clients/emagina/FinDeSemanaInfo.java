package es.gossan.intranet.app.controller.clients.emagina;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.clients.emagina.InfoContratacion;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.it.data.clients.EmaginaBeGossanService;
import es.gossan.intranet.it.data.exception.DataErrorException;
import es.gossan.intranet.it.data.exception.DataRuleException;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FinDeSemanaInfo {

    private static Logger LOGGER = LogManager.getLogger(FinDeSemanaInfo.class);

    @Autowired
    private EmaginaBeGossanService emaginaBeGossanService;

    @RequestMapping(value = "/fin-de-semana-info", method = RequestMethod.POST)
    public List<InfoContratacion> finDeSemanaInfo() {
        try {
            return emaginaBeGossanService.finDeSemanaInformacionPaquete(Context.app.getUser().getCodCliente());
        } catch (DataRuleException | DataErrorException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
