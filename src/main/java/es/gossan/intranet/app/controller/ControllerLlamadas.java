package es.gossan.intranet.app.controller;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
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
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.intranet.app.dto.BolsaRestDTO;
import es.gossan.intranet.app.dto.LlamadasRestDTO;
import es.gossan.intranet.app.dto.ResumenLlamadasRestDTO;
import es.gossan.intranet.app.service.AbonadoServicioCCService;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.AbonadosDescTarifCCService;
import es.gossan.intranet.app.service.AcumuladoRAService;
import es.gossan.intranet.app.service.BolsasMKRAService;
import es.gossan.intranet.app.service.BolsasMinutosRAService;
import es.gossan.intranet.app.service.LlamadaRAService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.app.service.PeriodosBIService;
import es.gossan.intranet.app.util.ConvertDTO;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.it.data.ra.LlamadaRABeGossanService;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerLlamadas {

    private static Logger LOGGER = LogManager.getLogger(ControllerLlamadas.class);

    @Autowired
    private AbonadosCCService abonadosCCService;

    @Autowired
    private PeriodosBIService periodosBIService;

    @Autowired
    private AcumuladoRAService acumuladoRAService;

    @Autowired
    private LlamadaRAService llamadaRAService;

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private AbonadosDescTarifCCService abonadosDescTarifCCService;

    @Autowired
    private BolsasMKRAService bolsasMKRAService;

    @Autowired
    private BolsasMinutosRAService bolsasMinutosRAService;

    @Autowired
    private AbonadoServicioCCService abonadoServicioCCService;

    @Autowired
    LlamadaRABeGossanService llamadaRABeGossanService;

    @RequestMapping(value = "/llamadas/{telefono}/periodo/", method = RequestMethod.GET)
    public LlamadasRestDTO llamadas(@PathVariable String telefono) {
        return llamadas(telefono, null);
    }

    @RequestMapping(value = "/llamadas/{telefono}/periodo/{periodo}", method = RequestMethod.GET)
    public LlamadasRestDTO llamadas(@PathVariable String telefono, @PathVariable String periodo) {
        try {
            LlamadasRestDTO llamadasRest = new LlamadasRestDTO();
            AbonadosCCDTO abonadosCC = null;
            PeriodosBIDTO periodoBI = null;
            List<PeriodosBIDTO> listPeriodosBI = null;
            AcumuladoRADTO acumuladoRA = null;
            List<AcumuladoRADTO> listAcumuladoRA = null;
            List<ResumenLlamadasRestDTO> listResumenLlamadasRest = null;
            LlamadaRADTO llamadaRA = null;
            List<LlamadaRADTO> listLlamadaRA = null;
            AbonadoServicioCCDTO abonadoServicioCC = null;
            List<AbonadoServicioCCDTO> listAbonadoServicioCC = null;

            // Busco el abonado activo del cliente y teléfono indicado
            abonadosCC = new AbonadosCCDTO();
            abonadosCC.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
            abonadosCC.setTxtTerminal(telefono);

            abonadosCC = obtenerAbonadoActivo(abonadosCCService.abonadosClienteTxtTerminalOrderFecBaja(abonadosCC));

            if (abonadosCC != null) {
                // Si no nos llega el periodo, buscamos el periodo actual
                if (StringUtils.isBlank(periodo)) {
                    listPeriodosBI = periodosBIService.periodosAbonado(abonadosCC);

                    if (!listPeriodosBI.isEmpty()) {
                        periodoBI = listPeriodosBI.get(0);
                    }
                } else {
                    periodoBI = new PeriodosBIDTO(Long.parseLong(periodo));
                }

                // Si hay periodo buscamos la información relacionada con las llamadas
                if (periodoBI != null) {
                    // Obtengo la información de ra_acumulado
                    acumuladoRA = new AcumuladoRADTO();
                    acumuladoRA.setCodCliente(Context.app.getUser().getCodCliente());
                    acumuladoRA.setCodAbonado(abonadosCC.getId());
                    acumuladoRA.setCodPeriodo(periodoBI.getId());

                    listAcumuladoRA = acumuladoRAService.find(acumuladoRA);

                    for (AcumuladoRADTO acumuladoRALoop : listAcumuladoRA) {
                        listResumenLlamadasRest = ConvertDTO.convertToResumenLLamadasRestDTO(acumuladoRALoop);

                        for (ResumenLlamadasRestDTO resumenLlamadasRestLoop : listResumenLlamadasRest) {
                            llamadasRest.getResumen().add(resumenLlamadasRestLoop);
                        }
                    }

                    // Obtengo las llamadas
                    llamadaRA = new LlamadaRADTO();
                    llamadaRA.setCodCliente(Context.app.getUser().getCodCliente());
                    llamadaRA.setCodAbonado(abonadosCC.getId());
                    llamadaRA.setCodPeriodo(periodoBI.getId());

                    listLlamadaRA = llamadaRAService.find(llamadaRA);

                    // Si no hay llamadas posiblemente se hayan pasado a postgresql, hacemos la petición a be-gossan
                    if (listLlamadaRA.isEmpty()) {
                        listLlamadaRA = llamadaRABeGossanService.legacy(llamadaRA);
                    }

                    for (LlamadaRADTO llamadaRALoop : listLlamadaRA) {
                        llamadasRest.getDetalle().add(ConvertDTO.convertToDetalleLlamadasRESTDTO(llamadaRALoop));
                    }

                    obtenerBolsasMinutos(llamadasRest, Context.app.getUser().getCodCliente(), abonadosCC.getId(), periodoBI.getId());
                }

                // Obtengos los servicios contratados
                abonadosCC = abonadosCCService.findById(abonadosCC);

                llamadasRest.setPaquete(ConvertDTO.convertToPaqueteRestDTO(abonadosCC));

                if (UtilsEnum.instance.esTelefono(llamadasRest.getPaquete().getTxtAbonado())) {

                    llamadasRest.getPaquete().getServicios().add(llamadasRest.getPaquete().getTxtAbonado());

                    if (!StringUtils.isBlank(llamadasRest.getPaquete().getTxtPlanTarifario())) {
                        llamadasRest.getPaquete().getServicios().add(llamadasRest.getPaquete().getTxtPlanTarifario());
                    } else {
                        // Obtenemos los servicios opcionales
                        abonadoServicioCC = new AbonadoServicioCCDTO();
                        abonadoServicioCC.setAbonado(abonadosCC);
                        abonadoServicioCC.setVigente(true);

                        listAbonadoServicioCC = abonadoServicioCCService.find(abonadoServicioCC);

                        for (AbonadoServicioCCDTO abonadoServicioCCLoop : listAbonadoServicioCC) {
                            llamadasRest.getPaquete().getServicios().add(abonadoServicioCCLoop.getServicio().getName());
                        }
                    }

                }
            }

            return llamadasRest;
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

    private AbonadosCCDTO obtenerAbonadoActivo(List<AbonadosCCDTO> listAbonadosCCDTO) {
        AbonadosCCDTO abonadoCC = null;

        if (!listAbonadosCCDTO.isEmpty()) {
            for (AbonadosCCDTO abonadosCCLoop : listAbonadosCCDTO) {
                if (abonadoCC == null) {
                    abonadoCC = abonadosCCLoop;
                } else {
                    if (abonadosCCLoop.getFecBaja() == null) {
                        abonadoCC = abonadosCCLoop;
                    }
                }
            }
        }

        return abonadoCC;
    }

    @SuppressWarnings("deprecation")
    private void obtenerBolsasMinutos(LlamadasRestDTO llamadasRest, Long codCliente, Long codAbonado, Long codPeriodo)
            throws BusinessException, RuleException {
        List<AbonadosCCDTO> listAbonadosCC = null;
        ParamGSDTO paramGS = null;
        AbonadosDescTarifCCDTO abonadosDescTarifCC = null;
        List<AbonadosDescTarifCCDTO> listAbonadosDescTarifCC = null;
        DescuLlamadaMKRADTO descuLlamadaMKRADTO = null;
        List<BolsasMKRADTO> listBolsasMKRA = null;
        BolsasMinutosRADTO bolsasMinutosRA = null;
        List<BolsasMinutosRADTO> listBolsasMinutosRADTO = null;
        BolsaRestDTO bolsaRest = null;

        listAbonadosCC = abonadosCCService.abonadosCodSecVigentes(new AbonadosCCDTO(codAbonado));

        if (listAbonadosCC != null && !listAbonadosCC.isEmpty()) {
            descuLlamadaMKRADTO = new DescuLlamadaMKRADTO();
            descuLlamadaMKRADTO.setPlanTarif(listAbonadosCC.get(0).getPlanTarifario());
            descuLlamadaMKRADTO.setListCodPatronDescuento(new ArrayList<>());

            // Si está activa la funcionalidad de descuento tarifario, hay que buscarlos
            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.DESC_TARIF_COMPATIBLE);
            if (paramGS != null && !paramGS.getValor().equalsIgnoreCase("1")) {
                abonadosDescTarifCC = new AbonadosDescTarifCCDTO();
                abonadosDescTarifCC.setAbonado(listAbonadosCC.get(0));

                listAbonadosDescTarifCC = abonadosDescTarifCCService.find(abonadosDescTarifCC);

                for (AbonadosDescTarifCCDTO abonadosDesTarifCCLoop : listAbonadosDescTarifCC) {
                    descuLlamadaMKRADTO.getListCodPatronDescuento().add(abonadosDesTarifCCLoop.getDescuento().getId());
                }
            } else {
                descuLlamadaMKRADTO.getListCodPatronDescuento().add(listAbonadosCC.get(0).getDescuentoTarifario().getId());
            }

            // Si no tienen asignado ningún descuento tarifario no hacemos nada
            if (!descuLlamadaMKRADTO.getListCodPatronDescuento().isEmpty()) {
                listBolsasMKRA = bolsasMKRAService.bolsasPlanTarifDescuento(descuLlamadaMKRADTO);

                for (BolsasMKRADTO bolsasMKRALoop : listBolsasMKRA) {
                    bolsaRest = ConvertDTO.convert(bolsasMKRALoop);

                    // Para cada bolsa, recupero el estado
                    bolsasMinutosRA = new BolsasMinutosRADTO();
                    bolsasMinutosRA.setCodCliente(codCliente);
                    bolsasMinutosRA.setCodAbonado(codAbonado);
                    bolsasMinutosRA.setCodPeriodo(codPeriodo);
                    bolsasMinutosRA.setId(bolsasMKRALoop.getId());

                    listBolsasMinutosRADTO = bolsasMinutosRAService.find(bolsasMinutosRA);

                    if (listBolsasMinutosRADTO == null || listBolsasMinutosRADTO.isEmpty()
                            || listBolsasMinutosRADTO.get(0).getNumMinutoslibersActual() == null) {
                        bolsaRest.setConsumido(0d);
                    } else {
                        bolsaRest.setConsumido(Math.ceil((bolsaRest.getTotal() - ((double) listBolsasMinutosRADTO.get(0).getNumMinutoslibersActual()
                                / (bolsaRest.getIndTipo().intValue() == 0 ? 60 : 1024))) * 100) / 100);
                    }

                    llamadasRest.getBolsa().add(bolsaRest);
                }
            }
        }
    }
}
