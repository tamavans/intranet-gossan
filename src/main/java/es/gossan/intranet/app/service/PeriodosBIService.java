package es.gossan.intranet.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.intranet.app.mapper.PeriodosBIMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@Component("periodosBIService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class PeriodosBIService extends BasicServiceImpl<PeriodosBIDTO, PeriodosBIMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -3060047479019444374L;

    public void PeriodosCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(PeriodosBIMapper dao) {
        super.setDao(dao);
    }

    public List<PeriodosBIDTO> periodosAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException {
        try {
            return this.getDao().periodosAbonado(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
