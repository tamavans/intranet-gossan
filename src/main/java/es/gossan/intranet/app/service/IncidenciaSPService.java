package es.gossan.intranet.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.intranet.app.mapper.IncidenciasSPMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@Component("incidenciaSPService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class IncidenciaSPService extends BasicServiceImpl<IncidenciasSPDTO, IncidenciasSPMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = 8820292696267616340L;

    public IncidenciaSPService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(IncidenciasSPMapper dao) {
        super.setDao(dao);
    }

    public List<IncidenciasSPDTO> facturasImpagadas(IncidenciasSPDTO entity) throws BusinessException, RuleException {
        try {
            return this.getDao().facturasImpagadas(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public List<IncidenciasSPDTO> incidenciasDeFacturas(IncidenciasSPDTO entity) throws BusinessException, RuleException {
        try {
            return this.getDao().incidenciasDeFacturas(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
