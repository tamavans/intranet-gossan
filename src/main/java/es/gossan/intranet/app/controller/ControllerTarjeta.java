package es.gossan.intranet.app.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.intranet.app.service.ClienteCCService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.it.data.co.PasarelaPagoCOBeGossanService;

@RestController
@RequestMapping("/tarjeta")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerTarjeta {

    private static Logger LOGGER = LogManager.getLogger(ControllerTarjeta.class);

    @Autowired
    private ClienteCCService clienteCCService;

    @Autowired
    private PasarelaPagoCOBeGossanService pasarelaPagoCOBeGossanService;

    @RequestMapping(value = "/vincular", method = RequestMethod.GET)
    public PayDTO vincular() {
        try {
            PayDTO pay = null;
            ClienteCCDTO clienteCC = clienteCCService.findById(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

            if (clienteCCService.puedeAsociarTarjeta(clienteCC) || clienteCCService.puedeModificarTarjeta(clienteCC)) {
                pay = pasarelaPagoCOBeGossanService.genCreateReferenceWithSign(clienteCC);
            }

            return pay;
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

    @RequestMapping(value = "/desvincular", method = RequestMethod.DELETE)
    public void desvincular() {
        try {
            ClienteCCDTO clienteCC = clienteCCService.findById(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

            if (clienteCCService.puedeDesvincularTarjeta(clienteCC)) {
                pasarelaPagoCOBeGossanService.deleteReference(clienteCC);
            }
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
