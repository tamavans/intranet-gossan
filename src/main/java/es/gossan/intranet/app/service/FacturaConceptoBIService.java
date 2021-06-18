package es.gossan.intranet.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.intranet.app.mapper.FacturaConceptoBIMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;

@Component("facturaConceptoBIService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FacturaConceptoBIService extends BasicServiceImpl<FacturaConceptoBIDTO, FacturaConceptoBIMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -7601387446379881824L;

    public FacturaConceptoBIService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(FacturaConceptoBIMapper dao) {
        super.setDao(dao);
    }

    public List<FacturaConceptoBIDTO> pagoFactura(FacturaConceptoBIDTO dto) throws BusinessException {
        try {
            return getDao().pagoFactura(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
