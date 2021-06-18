package es.gossan.intranet.app.controller.clients.emagina;

import java.util.ArrayList;
import java.util.List;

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
import es.gossan.intranet.app.dto.HomeRestDTO;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerHome {

    private static Logger LOGGER = LogManager.getLogger(ControllerHome.class);

    @Autowired
    private AbonadosCCService abonadosCCService;

    @Autowired
    private ParamGSService paramGSService;

    @RequestMapping(value = "/home", method = RequestMethod.GET)
    public HomeRestDTO home() {
        try {
            HomeRestDTO homeRest = new HomeRestDTO();
            ParamGSDTO paramGS = null;
            AbonadosCCDTO abonadosCC = null;
            List<AbonadosCCDTO> listAbonadosCC = null;
            List<Long> listCodPaquete = null;

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_PAQUETES_FINES_DE_SEMANA);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                listCodPaquete = new ArrayList<>();

                for (String strCodPaqueteLoop : paramGS.getValor().split(paramGS.getToken())) {
                    listCodPaquete.add(Long.parseLong(strCodPaqueteLoop));
                }

                abonadosCC = new AbonadosCCDTO();
                abonadosCC.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
                abonadosCC.setListCodPaquete(listCodPaquete);

                listAbonadosCC = abonadosCCService.find(abonadosCC);

                homeRest.setFinDeSemana(listAbonadosCC != null && !listAbonadosCC.isEmpty());
            }

            return homeRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
