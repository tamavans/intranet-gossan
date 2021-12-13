package es.gossan.intranet.app.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.intranet.app.dto.FacturaRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.app.service.CarteraCOService;
import es.gossan.intranet.app.service.FacturaBIService;
import es.gossan.intranet.app.service.IncidenciaSPService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.app.util.ConvertDTO;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerFacturas {

    private static Logger LOGGER = LogManager.getLogger(ControllerFacturas.class);

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private FacturaBIService facturaBIService;

    @Autowired
    private CarteraCOService carteraCOService;

    @Autowired
    private IncidenciaSPService incidenciasSPService;

    @RequestMapping(value = "/facturas", method = RequestMethod.GET)
    public List<FacturaRestDTO> facturas() {
        try {
            ParamGSDTO paramGS = null;
            boolean pagoFacturaActivo;
            FacturaBIDTO facturaBI = null;
            FacturaRestDTO facturaRest = null;
            CarteraCODTO carteraCO = null;
            List<CarteraCODTO> listCarteraCO = null;
            List<FacturaRestDTO> listFacturaRest = new ArrayList<>();
            Map<Long, Long> facturasIncidencias = null;
            IncidenciasSPDTO incidenciasSP = null;

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_PAGAR_FACTURA);
            pagoFacturaActivo = (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && paramGS.getValor().equalsIgnoreCase("1"));

            facturaBI = new FacturaBIDTO();

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_FACT_CONTABILIDAD);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && paramGS.getValor().equalsIgnoreCase("1")) {
                facturaBI.setIndPacontable(1);
            } else {
                facturaBI.setIndPacobros(1);
            }

            facturaBI.setCodCliente(Context.app.getUser().getCodCliente());

            for (FacturaBIDTO facturaBILoop : facturaBIService.find(facturaBI)) {
                facturaRest = ConvertDTO.convert(facturaBILoop);

                carteraCO = new CarteraCODTO();
                carteraCO.setFactura(new FacturaBIDTO(facturaBILoop.getId()));

                listCarteraCO = carteraCOService.find(carteraCO);

                if (listCarteraCO != null && !listCarteraCO.isEmpty() && facturaBILoop.getTotFactura() > 0) {
                    facturaRest.setEstado(
                            UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_FACTURA_ESTADO_PENDIENTE));
                    if (facturaBILoop.getTipDocum() != 6) {
                        facturaRest.setIndEstado(pagoFacturaActivo ? 1 : 2);
                    } else {
                        facturaRest.setIndEstado(0);
                    }
                } else {
                    facturaRest
                            .setEstado(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_FACTURA_ESTADO_PAGADA));
                    facturaRest.setIndEstado(0);
                }

                listFacturaRest.add(facturaRest);
            }

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_FACT_INCIDENCIAS_IMPAGO);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && paramGS.getValor().equalsIgnoreCase("1")) {
                facturasIncidencias = new HashMap<>();

                incidenciasSP = new IncidenciasSPDTO();
                incidenciasSP.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

                for (IncidenciasSPDTO incidenciaSPLoop : incidenciasSPService.facturasImpagadas(incidenciasSP)) {
                    if (!facturasIncidencias.containsKey(incidenciaSPLoop.getFactura().getId())) {
                        facturasIncidencias.put(incidenciaSPLoop.getFactura().getId(), incidenciaSPLoop.getId());
                    }
                }

                if (!facturasIncidencias.isEmpty() && !listFacturaRest.isEmpty()) {
                    for (FacturaRestDTO facturaRestLoop : listFacturaRest) {
                        if (facturasIncidencias.containsKey(facturaRestLoop.getId())) {
                            facturaRestLoop.setIncidencia(facturasIncidencias.get(facturaRestLoop.getId()));
                        }
                    }
                }
            }

            return listFacturaRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
