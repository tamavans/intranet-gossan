package es.gossan.intranet.app.controller.clients.emagina;

import java.util.Date;
import java.util.GregorianCalendar;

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
public class FinDeSemanaBajaDia {

    private static Logger LOGGER = LogManager.getLogger(FinDeSemanaBajaDia.class);

    @Autowired
    private EmaginaBeGossanService emaginaBeGossanService;

    @RequestMapping(value = "/fin-de-semana-baja-dia", method = RequestMethod.POST)
    public GenericResponseRestDTO finDeSemanaBajaDia(@RequestBody InfoContratacion infoContratacion) {
        try {
            GenericResponseRestDTO genericResponseRest = new GenericResponseRestDTO();

            try {
                Long minTime = null;
                GregorianCalendar gc = null;

                if (!infoContratacion.getContrato().getCodCliente().equals(Context.app.getUser().getCodCliente())) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "El cliente del contrato no coincide con el identificado");
                }

                gc = new GregorianCalendar();
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                gc.set(GregorianCalendar.MILLISECOND, 0);
                gc.set(GregorianCalendar.SECOND, 0);
                gc.set(GregorianCalendar.MINUTE, 0);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 0);
                minTime = gc.getTimeInMillis();

                for (Date diaLoop : infoContratacion.getDias()) {
                    gc.setTime(diaLoop);

                    if (gc.getTimeInMillis() < minTime) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Fecha de baja no válida");
                    }
                }

                emaginaBeGossanService.finDeSemanaAnularContratacionServicioDiario(infoContratacion);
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
