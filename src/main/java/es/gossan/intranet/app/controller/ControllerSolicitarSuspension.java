package es.gossan.intranet.app.controller;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.dto.SuspensionRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.app.service.PenalizacionAbonadoCCService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.it.data.cc.AbonadoServicioCCBeGossanService;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerSolicitarSuspension {

    private static Logger LOGGER = LogManager.getLogger(ControllerSolicitarSuspension.class);

    @Autowired
    private AbonadosCCService abonadosCCService;

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private PenalizacionAbonadoCCService penalizacionAbonadoCCService;

    @Autowired
    private AbonadoServicioCCBeGossanService abonadoServicioCCBeGossanService;

    @RequestMapping(value = "/solicitar_suspension", method = RequestMethod.POST)
    public GenericResponseRestDTO solicitarSuspension(@RequestBody SuspensionRestDTO suspensionRest) {
        try {
            GenericResponseRestDTO genericResponseRest = new GenericResponseRestDTO();
            ParamGSDTO paramGS = null;
            AbonadoServicioCCDTO abonadoServicioCC = null;

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_SUSPENSIONES);
            if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Faltan parámetro " + FinalParamGSEnum.REST_WCLIENTES_SUSPENSIONES.getKey());
            }

            this.validaciones(suspensionRest);

            if (this.validarFechas(suspensionRest.getFechaInicio(), suspensionRest.getFechaFin(), Context.app.getUser().getLang(),
                    genericResponseRest)) {

                this.validarDatosDeSuspension(Context.app.getUser().getCodCliente(), suspensionRest);

                // si no es valida ...
                if (!suspensionRest.isActiva()) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Suspensión no válida");
                }

                abonadoServicioCC = new AbonadoServicioCCDTO();
                abonadoServicioCC.setAbonado(new AbonadosCCDTO(suspensionRest.getCodAbonado()));
                abonadoServicioCC.setFecDesde(suspensionRest.getFechaInicio());
                abonadoServicioCC.setFecHasta(suspensionRest.getFechaFin());

                abonadoServicioCCBeGossanService.altaSuspencion(abonadoServicioCC);

                genericResponseRest.setError(false);
            }

            return genericResponseRest;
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

    private void validaciones(SuspensionRestDTO suspensionRest) throws BusinessException {
        if (suspensionRest.getFechaInicio() == null || suspensionRest.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos o contiene valores no válidos");
        }
    }

    private boolean validarFechas(Date fecIni, Date fecFin, String locale, GenericResponseRestDTO genericResponseRest) {
        boolean valido = true;
        GregorianCalendar gc = null;

        gc = new GregorianCalendar();
        gc.setTime(fecIni);
        gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
        fecIni = gc.getTime();

        if (fecFin != null) {
            gc = new GregorianCalendar();
            gc.setTime(fecFin);
            gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
            fecFin = gc.getTime();
        }

        // 1 FECHA DE INCIO < FEC FIN
        if (fecFin != null && fecIni.compareTo(fecFin) >= 0) {
            valido = false;
            genericResponseRest.setError(true);
            // Las fecha de inicio debe ser inferior al fecha Fin
            genericResponseRest.addMsg(UtilsMessageEnum.lang.getMessage(locale, FinalMessageKey.REST_SUSPENSION_FECINICIO));
        }

        // 2 FEC_INICO >= SYSDATE +5
        gc = new GregorianCalendar();
        gc.add(GregorianCalendar.DAY_OF_YEAR, 4);// hacemos un before, si 5 días dejamos entrar
        if (!gc.getTime().before(fecIni)) {
            valido = false;
            genericResponseRest.setError(true);
            // No se puede solicitar una solcitud con menos de 5días de antelación
            genericResponseRest.addMsg(UtilsMessageEnum.lang.getMessage(locale, FinalMessageKey.REST_SUSPENSION_FECINICIO_ANTELACION));
        }
        gc = null;

        // 3 AÑOS INICIO FIN <= AÑO ACTAL +1
        if (fecIni.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().getYear() > LocalDate.now().getYear() + 1
                || (fecFin != null && fecFin.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().getYear() > LocalDate.now().getYear() + 1)) {
            valido = false;
            genericResponseRest.setError(true);
            // El año de inicio/ fin no puede ser superior a ....
            genericResponseRest.addMsg(UtilsMessageEnum.lang.getMessage(locale, FinalMessageKey.REST_SUSPENSION_LIMITE_ANIO,
                    String.valueOf(LocalDate.now().getYear() + 1)));
        }

        return valido;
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

    private void validarDatosDeSuspension(Long codCliente, SuspensionRestDTO s) throws BusinessException, RuleException {
        // COMPROBAR QUE EL ABONADO PERTENECE AL CLIENTE SINO --> BADREQUEST
        // COMPROBAR QUE EL ABONAOD NO ESTA DE BAJA
        // SIN SUSPENSIONES A FUTURO
        // SIN PENALIZACIONES/ PERMANENCIA
        AbonadosCCDTO abonadoCC = null;
        List<PenalizacionAbonadoCCDTO> listPenalizacionAbonadoCC = null;
        Calendar calendar = null;
        Calendar fechaFinPenalizacion = null;

        s.setActiva(false);

        abonadoCC = new AbonadosCCDTO();
        abonadoCC.setId(s.getCodAbonado());
        abonadoCC.setCliente(new ClienteCCDTO(codCliente));

        if (abonadosCCService.abonadoActivoSinSuspensionFelix(abonadoCC) > 0) {
            s.setActiva(true);

            // CHECK: SIN PENALIZACIONES/ PERMANENCIA
            listPenalizacionAbonadoCC = penalizacionAbonadoCCService.find(new PenalizacionAbonadoCCDTO(s.getCodAbonado()));

            for (PenalizacionAbonadoCCDTO penalizacionAbonadoCC : listPenalizacionAbonadoCC) {
                if (s.isActiva()) {
                    fechaFinPenalizacion = this.calcularFechaFinPenalizacion(penalizacionAbonadoCC.getFecDesde(),
                            penalizacionAbonadoCC.getPenalizacion().getNumDuracion(), penalizacionAbonadoCC.getIndTipo());

                    calendar = Calendar.getInstance();

                    if (calendar.compareTo(fechaFinPenalizacion) <= 0) {
                        s.setActiva(false);
                    }
                }
            }
        }
    }
}
