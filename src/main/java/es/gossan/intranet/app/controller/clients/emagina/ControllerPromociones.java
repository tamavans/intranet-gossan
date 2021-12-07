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
import es.gossan.intranet.app.dto.PromocionesRestDTO;
import es.gossan.intranet.app.service.AbonadosCCService;
import es.gossan.intranet.app.service.ClienteCCService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerPromociones {

    private static Logger LOGGER = LogManager.getLogger(ControllerPromociones.class);

    @Autowired
    private AbonadosCCService abonadosCCService;

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private ClienteCCService clienteCCService;

    @RequestMapping(value = "/promociones", method = RequestMethod.GET)
    public List<PromocionesRestDTO> promociones() {
        try {
            List<PromocionesRestDTO> listPromocionesRest = new ArrayList<>();
            ClienteCCDTO clienteCC = null;
            ParamGSDTO paramGS = null;
            AbonadosCCDTO abonadoCC = null;
            List<Long> listCodPaquete = null;

            clienteCC = clienteCCService.findById(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

            if (!StringUtils.isBlank(clienteCC.getTxtEmail())
                    && (!StringUtils.isBlank(clienteCC.getTxtNumtelf1()) || !StringUtils.isBlank(clienteCC.getTxtNumtelf2()))) {

                paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_TVPLUS_PLAN_FREE);
                if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                    abonadoCC = new AbonadosCCDTO();
                    abonadoCC.setCliente(clienteCC);

                    if (abonadosCCService.emaginaPromoTvplusPlanFree(abonadoCC) == 0) {
                        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_TVPLUS_PACK);
                        if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                    "Falta parámetro " + FinalParamGSEnum.REST_WCLIENTES_EMAGINA_TVPLUS_PACK.getKey());
                        }

                        listCodPaquete = new ArrayList<>();

                        for (String strCodPaqueteLoop : paramGS.getValor().split(paramGS.getToken())) {
                            listCodPaquete.add(Long.parseLong(strCodPaqueteLoop));
                        }

                        abonadoCC.setListCodPaquete(listCodPaquete);

                        if (abonadosCCService.emaginaPromoTvplusPlanFreeCondicionContratacion(abonadoCC) > 0) {
                            listPromocionesRest.add(new PromocionesRestDTO("promo-emagina-tv.html", "./assets/img/banner-acceso-servicio.jpg"));
                        }
                    }
                }

                if (listPromocionesRest.isEmpty()) {
                    paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_EMAGINA_PROMO_TV_NADAL_21);
                    if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                        abonadoCC = new AbonadosCCDTO();
                        abonadoCC.setCliente(clienteCC);

                        if (abonadosCCService.emaginaPromoTvNadal21(abonadoCC) > 0) {
                            listPromocionesRest.add(new PromocionesRestDTO("promo-emagina-nadal-21.html",
                                    "./assets/img/banner-promo-emagina-nada-21_escritorio.png"));
                        }
                    }
                }
            }

            return listPromocionesRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
