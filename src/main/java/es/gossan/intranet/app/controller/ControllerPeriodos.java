package es.gossan.intranet.app.controller;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.intranet.app.dto.PeriodoRestDTO;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.PeriodosBIService;
import es.gossan.intranet.app.util.ConvertDTO;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerPeriodos {

    private static Logger LOGGER = LogManager.getLogger(ControllerPeriodos.class);

    @Autowired
    private AbonadosCCService abonadosCCService;

    @Autowired
    private PeriodosBIService periodosBIService;

    @RequestMapping(value = "/periodos/{telefono}", method = RequestMethod.GET)
    public List<PeriodoRestDTO> periodos(@PathVariable String telefono) {
        try {
            List<PeriodoRestDTO> listPeriodoRest = new ArrayList<>();
            List<AbonadosCCDTO> listAbonadosCC;
            AbonadosCCDTO abonadosCC;
            List<PeriodosBIDTO> listPeriodosBI;

            abonadosCC = new AbonadosCCDTO();
            abonadosCC.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
            abonadosCC.setTxtTerminal(telefono);

            listAbonadosCC = abonadosCCService.abonadosClienteTxtTerminalOrderFecBaja(abonadosCC);

            if (listAbonadosCC != null & !listAbonadosCC.isEmpty()) {
                listPeriodosBI = periodosBIService.periodosAbonado(listAbonadosCC.get(0));

                for (PeriodosBIDTO periodosBILoop : listPeriodosBI) {
                    listPeriodoRest.add(ConvertDTO.convert(periodosBILoop));
                }
            }

            return listPeriodoRest;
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
