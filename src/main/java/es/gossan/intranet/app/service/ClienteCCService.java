package es.gossan.intranet.app.service;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.mapper.ClienteCCMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@Component("clienteCCService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ClienteCCService extends BasicServiceImpl<ClienteCCDTO, ClienteCCMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -8709114463695068466L;

    @Autowired
    private ParamGSService paramGSService;

    @Autowired
    private FormaPagoCOService formaPagoCOService;

    public ClienteCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(ClienteCCMapper dao) {
        super.setDao(dao);
    }

    public List<ClienteCCDTO> clienteRecuperarPasswd(ClienteCCDTO entity) throws BusinessException, RuleException {
        try {
            return this.getDao().clienteRecuperarPasswd(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public List<ClienteCCDTO> clienteRecuperarPasswdDNI(ClienteCCDTO entity) throws BusinessException, RuleException {
        try {
            return this.getDao().clienteRecuperarPasswdDNI(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public void updateClienteRecuperarPasswd(ClienteCCDTO entity) throws BusinessException, RuleException {
        try {
            this.getDao().updateClienteRecuperarPasswd(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public boolean puedeAsociarTarjeta(ClienteCCDTO entity) throws BusinessException, RuleException {
        ParamGSDTO paramGS = null;
        FormaPagoCODTO formaPagoCO = null;

        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_VINCULAR_TARJETA);
        if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
            return false;
        }

        formaPagoCO = formaPagoCOService.findById(entity.getFormapago());

        if (formaPagoCO.getIndTipo() == FormaPagoEnum.TARJETA.getId()) {
            return false;
        } else {
            return true;
        }
    }

    public boolean puedeModificarTarjeta(ClienteCCDTO entity) throws BusinessException, RuleException {
        ParamGSDTO paramGS = null;
        FormaPagoCODTO formaPagoCO = null;

        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_VINCULAR_TARJETA);
        if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
            return false;
        }

        formaPagoCO = formaPagoCOService.findById(entity.getFormapago());

        if (formaPagoCO.getIndTipo() == FormaPagoEnum.TARJETA.getId()) {
            return true;
        } else {
            return false;
        }
    }

    public boolean puedeDesvincularTarjeta(ClienteCCDTO entity) throws BusinessException, RuleException {
        ParamGSDTO paramGS = null;
        FormaPagoCODTO formaPagoCO = null;

        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_VINCULAR_TARJETA);
        if (paramGS == null || StringUtils.isBlank(paramGS.getValor())) {
            return false;
        }

        formaPagoCO = formaPagoCOService.findById(entity.getFormapago());

        if (formaPagoCO.getIndTipo() == FormaPagoEnum.TARJETA.getId()) {

            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_DESVINCULAR_TARJETA);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}
