package es.gossan.intranet.app.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.dto.FacturaRestDTO;
import es.gossan.intranet.app.service.FacturaBIService;
import es.gossan.intranet.app.service.FacturaConceptoBIService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.app.util.ConvertDTO;
import es.gossan.intranet.core.AESEnum;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.it.data.clients.EmaginaBeGossanService;
import es.gossan.intranet.it.data.co.PasarelaPagoCOBeGossanService;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerPagoFactura {

    private static Logger LOGGER = LogManager.getLogger(ControllerPagoFactura.class);

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private FacturaBIService facturaBIService;

    @Autowired
    private PasarelaPagoCOBeGossanService pasarelaPagoCOBeGossanService;

    @Autowired
    EmaginaBeGossanService emaginaBeGossanService;

    @Autowired
    private FacturaConceptoBIService facturaConceptoBIService;

    @GetMapping(value = "/pago_factura/{id}")
    public FacturaRestDTO pagoFactura(@PathVariable String id) {
        return this.pagoFactura(id, false);
    }

    @GetMapping(value = "/pago_factura_bizum/{id}")
    public FacturaRestDTO pagoFacturaBizum(@PathVariable String id) {
        return this.pagoFactura(id, true);
    }

    private FacturaRestDTO pagoFactura(String id, boolean forBizum) {
        try {
            FacturaBIDTO facturaBI = null;
            FacturaConceptoBIDTO facturaConceptoBI = null;
            ParamGSDTO paramGS = null;
            FacturaRestDTO facturaRest = null;

            facturaBI = new FacturaBIDTO();
            facturaBI.setClienteDTO(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
            facturaBI.setId(Long.parseLong(AESEnum.instance.decode(id)));

            facturaBI = facturaBIService.pagoFactura(facturaBI);

            if (facturaBI != null) {
                facturaConceptoBI = new FacturaConceptoBIDTO();
                facturaConceptoBI.setFactura(facturaBI);

                facturaBI.setConceptos(facturaConceptoBIService.pagoFactura(facturaConceptoBI));

                facturaRest = ConvertDTO.convert(facturaBI);

                try {
                    paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_PAY);
                    if (paramGS != null) {
                        facturaRest.setDatosPago(emaginaBeGossanService.genPaySign(facturaBI));
                    } else {
                        if (forBizum)
                            facturaRest.setDatosPago(pasarelaPagoCOBeGossanService.genPaySignBizum(facturaBI));
                        else
                            facturaRest.setDatosPago(pasarelaPagoCOBeGossanService.genPaySign(facturaBI));
                    }

                    facturaRest.setIndEstado(1);
                } catch (BusinessException be) {
                    facturaRest.setIndEstado(0);
                    LOGGER.error(be.getMessage(), be);
                }
            } else {
                throw new RuleException("Factura no encontrada.");
            }

            return facturaRest;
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
