package es.gossan.intranet.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.intranet.app.mapper.AbonadosCCMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;

@Component("abonadosCCService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadosCCService extends BasicServiceImpl<AbonadosCCDTO, AbonadosCCMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -5782881861543565371L;

    public AbonadosCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(AbonadosCCMapper dao) {
        super.setDao(dao);
    }

    public Integer emaginaPromoTvplusPlanFree(AbonadosCCDTO entity) throws BusinessException {
        try {
            return this.getDao().emaginaPromoTvplusPlanFree(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public Integer emaginaPromoTvplusPlanFreeCondicionContratacion(AbonadosCCDTO entity) throws BusinessException {
        try {
            return this.getDao().emaginaPromoTvplusPlanFreeCondicionContratacion(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public List<AbonadosCCDTO> abonadosTelefonia(AbonadosCCDTO dto) throws BusinessException {
        try {
            return this.getDao().abonadosTelefonia(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public List<AbonadosCCDTO> abonadosClienteTxtTerminalOrderFecBaja(AbonadosCCDTO dto) throws BusinessException {
        try {
            return this.getDao().abonadosClienteTxtTerminalOrderFecBaja(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public List<AbonadosCCDTO> abonadosCodSecVigentes(AbonadosCCDTO dto) throws BusinessException {
        try {
            return this.getDao().abonadosCodSecVigentes(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public Integer abonadoActivoSinSuspensionFelix(AbonadosCCDTO entity) throws BusinessException {
        try {
            return this.getDao().abonadoActivoSinSuspensionFelix(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public Integer emaginaPromoTvNadal21(AbonadosCCDTO entity) throws BusinessException {
        try {
            return this.getDao().emaginaPromoTvNadal21(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
