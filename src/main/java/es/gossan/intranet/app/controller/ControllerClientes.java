package es.gossan.intranet.app.controller;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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

import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.intranet.app.dto.ClienteRestDTO;
import es.gossan.intranet.app.dto.PaqueteRestDTO;
import es.gossan.intranet.app.dto.SuspensionRestDTO;
import es.gossan.intranet.app.service.AbonadoServicioCCService;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.ClienteCCService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.app.service.PenalizacionAbonadoCCService;
import es.gossan.intranet.app.util.ConvertDTO;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerClientes {

    private static Logger LOGGER = LogManager.getLogger(ControllerClientes.class);

    @Autowired
    private ClienteCCService clienteCCService;

    @Autowired
    private AbonadoServicioCCService abonadoServicioCCService;

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private AbonadosCCService abonadosCCService;

    @Autowired
    private PenalizacionAbonadoCCService penalizacionAbonadoCCService;

    @RequestMapping(value = "/clientes", method = RequestMethod.GET)
    public ClienteRestDTO clientes() {
        try {
            ClienteRestDTO cliente = null;
            List<AbonadoServicioCCDTO> listAbonadoServicioCC = null;
            ParamGSDTO paramGS = null;
            AbonadoServicioCCDTO abonadoServicioCC = null;
            AbonadosCCDTO abonadosCC = null;
            ClienteCCDTO clienteCC = null;

            clienteCC = clienteCCService.findById(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

            cliente = ConvertDTO.convert(clienteCC);

            abonadosCC = new AbonadosCCDTO();
            abonadosCC.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
            abonadosCC.setVigente(true);

            for (AbonadosCCDTO abonadoCCDTOLoop : abonadosCCService.find(abonadosCC)) {
                cliente.getPaquetes().add(ConvertDTO.convertToPaqueteRestDTO(abonadoCCDTOLoop));
            }

            for (PaqueteRestDTO paqueteRestLoop : cliente.getPaquetes()) {
                if (UtilsEnum.instance.esTelefono(paqueteRestLoop.getTxtAbonado())) {

                    paqueteRestLoop.getServicios().add(paqueteRestLoop.getTxtAbonado());

                    if (!StringUtils.isBlank(paqueteRestLoop.getTxtPlanTarifario())) {
                        paqueteRestLoop.getServicios().add(paqueteRestLoop.getTxtPlanTarifario());
                    } else {
                        abonadoServicioCC = new AbonadoServicioCCDTO();
                        abonadoServicioCC.setAbonado(new AbonadosCCDTO(paqueteRestLoop.getCodAbonado()));
                        abonadoServicioCC.setVigente(true);

                        listAbonadoServicioCC = abonadoServicioCCService.find(abonadoServicioCC);

                        for (AbonadoServicioCCDTO abonadoServicioCCLoop : listAbonadoServicioCC) {
                            paqueteRestLoop.getServicios().add(abonadoServicioCCLoop.getServicio().getName());
                        }
                    }
                }
            }

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_SUSPENSIONES);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && !cliente.getPaquetes().isEmpty()) {
                this.comprobarSuspensiones(cliente);
            }

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_TVPLUS_PLAN);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && !cliente.getPaquetes().isEmpty()) {
                this.emaginaTvPlusPlan(cliente);
            }

            cliente.setPuedeAsociarTarjeta(clienteCCService.puedeAsociarTarjeta(clienteCC));
            cliente.setPuedeModificarTarjeta(clienteCCService.puedeModificarTarjeta(clienteCC));
            cliente.setPuedeDesvincularTarjeta(clienteCCService.puedeDesvincularTarjeta(clienteCC));

            return cliente;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void emaginaTvPlusPlan(ClienteRestDTO clienteRest) throws BusinessException, RuleException {
        AbonadosCCDTO abonadosCC = null;
        ParamGSDTO paramGS = null;
        List<Long> listCodPaquete = null;

        if (!StringUtils.isBlank(clienteRest.getMail()) && !StringUtils.isBlank(clienteRest.getTelefonos())) {
            abonadosCC = new AbonadosCCDTO();

            abonadosCC.setCliente(new ClienteCCDTO(clienteRest.getId()));

            if (abonadosCCService.emaginaPromoTvplusPlanFree(abonadosCC) == 0) {
                paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_TVPLUS_PACK);
                if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Falta parámetro " + FinalParamGSEnum.REST_WCLIENTES_EMAGINA_TVPLUS_PACK.getKey());
                }

                listCodPaquete = new ArrayList<>();

                for (String strCodPaqueteLoop : paramGS.getValor().split(paramGS.getToken())) {
                    listCodPaquete.add(Long.parseLong(StringUtils.trim(strCodPaqueteLoop)));
                }

                abonadosCC.setListCodPaquete(listCodPaquete);

                clienteRest.setPromoTV(abonadosCCService.emaginaPromoTvplusPlanFreeCondicionContratacion(abonadosCC) > 0);
            }
        }
    }

    private Calendar calcularFechaFinPenalizacion(Date fechaInicio, Long duracion, Integer tipo) {
        Calendar calendar = null;

        calendar = Calendar.getInstance();

        calendar.setTime(fechaInicio);

        if (tipo == 0) {
            calendar.add(Calendar.DAY_OF_MONTH, duracion.intValue());
        } else {
            calendar.add(Calendar.MONTH, duracion.intValue());
        }

        return calendar;
    }

    private void comprobarSuspensiones(ClienteRestDTO clienteRest) throws BusinessException, RuleException {
        List<AbonadosCCDTO> listAbonadosCC = null;
        AbonadosCCDTO abonadoCC = null;
        PenalizacionAbonadoCCDTO penalizacionAbonadoCC = null;
        List<PenalizacionAbonadoCCDTO> listPenalizacionAbonadoCC = null;
        Calendar calendar = null;
        Calendar fechaFinPenalizacion = null;
        AbonadoServicioCCDTO abonadoServicioCC = null;
        List<AbonadoServicioCCDTO> listAbonadoServicioCC = null;
        SuspensionRestDTO suspensionRest = null;

        for (PaqueteRestDTO paqueteRestLoop : clienteRest.getPaquetes()) {

            abonadoCC = new AbonadosCCDTO();
            abonadoCC.setId(paqueteRestLoop.getCodAbonado());
            abonadoCC.setVigente(true);
            abonadoCC.setCodProvision(1);

            listAbonadosCC = abonadosCCService.find(abonadoCC);

            if (listAbonadosCC != null && !listAbonadosCC.isEmpty()) {
                penalizacionAbonadoCC = new PenalizacionAbonadoCCDTO();
                penalizacionAbonadoCC.setCodAbonado(paqueteRestLoop.getCodAbonado());

                listPenalizacionAbonadoCC = penalizacionAbonadoCCService.find(penalizacionAbonadoCC);

                if (listPenalizacionAbonadoCC != null && !listPenalizacionAbonadoCC.isEmpty()) {
                    paqueteRestLoop.setEnableSuspension(true);

                    for (PenalizacionAbonadoCCDTO penalizacionAbonadoCCLoop : listPenalizacionAbonadoCC) {
                        if (paqueteRestLoop.isEnableSuspension()) {
                            fechaFinPenalizacion = calcularFechaFinPenalizacion(penalizacionAbonadoCCLoop.getFecDesde(),
                                    penalizacionAbonadoCCLoop.getPenalizacion().getNumDuracion(), penalizacionAbonadoCCLoop.getIndTipo());

                            calendar = Calendar.getInstance();

                            if (calendar.compareTo(fechaFinPenalizacion) <= 0) {
                                paqueteRestLoop.setEnableSuspension(false);
                            }
                        }
                    }
                } else {
                    paqueteRestLoop.setEnableSuspension(false);
                }
            }

            if (paqueteRestLoop.isEnableSuspension()) {
                abonadoServicioCC = new AbonadoServicioCCDTO();

                abonadoServicioCC.setAbonado(new AbonadosCCDTO(paqueteRestLoop.getCodAbonado()));
                abonadoServicioCC.setVigente(true);
                abonadoServicioCC.setServicio(new ServiciosMKDTO(-999l));

                listAbonadoServicioCC = abonadoServicioCCService.find(abonadoServicioCC);

                for (AbonadoServicioCCDTO abonadoServicioCCLoop : listAbonadoServicioCC) {
                    suspensionRest = ConvertDTO.convertToSuspensionRestDTO(abonadoServicioCCLoop);
                    suspensionRest.setActiva(true);
                    paqueteRestLoop.getSuspensionesDTO().add(suspensionRest);
                }
            }
        }
    }
}
