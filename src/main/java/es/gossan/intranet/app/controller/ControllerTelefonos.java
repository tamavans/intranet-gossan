package es.gossan.intranet.app.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import es.gossan.common.utils.UtilsEnum;
import es.gossan.intranet.app.dto.TelefonoRestDTO;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.util.ConvertDTO;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerTelefonos {

    private static Logger LOGGER = LogManager.getLogger(ControllerTelefonos.class);

    @Autowired
    private AbonadosCCService abonadosCCService;

    @RequestMapping(value = "/telefonos", method = RequestMethod.GET)
    public List<TelefonoRestDTO> telefonos() {
        try {
            List<TelefonoRestDTO> listTelefonoRest = new ArrayList<>();
            List<AbonadosCCDTO> listAbonadosCC = null;
            AbonadosCCDTO abonadoCC = null;
            Map<String, AbonadosCCDTO> mapAbonadosCC = new HashMap<>();

            abonadoCC = new AbonadosCCDTO();
            abonadoCC.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

            listAbonadosCC = abonadosCCService.abonadosTelefonia(abonadoCC);

            for (AbonadosCCDTO abonadoCCLoop : listAbonadosCC) {
                if (UtilsEnum.instance.esTelefono(abonadoCCLoop.getTxtTerminal())) {
                    // lo hacemos para controlar abonados con el mismo telefono estando de baja
                    if (mapAbonadosCC.containsKey(abonadoCCLoop.getTxtTerminal())) {
                        if (abonadoCCLoop.getFecBaja() == null) {
                            mapAbonadosCC.put(abonadoCCLoop.getTxtTerminal(), abonadoCCLoop);
                        }
                    } else {
                        mapAbonadosCC.put(abonadoCCLoop.getTxtTerminal(), abonadoCCLoop);
                    }
                }
            }

            if (!mapAbonadosCC.isEmpty()) {
                for (AbonadosCCDTO abonadoCCLoop : mapAbonadosCC.values()) {
                    listTelefonoRest.add(ConvertDTO.convertToTelefonoRestDTO(abonadoCCLoop));
                }
                Collections.sort(listTelefonoRest, (t1, t2) -> {
                    if (t1 == t2)
                        return 0;
                    return t1.getTelefono().compareTo(t2.getTelefono());
                });
            }

            return listTelefonoRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
