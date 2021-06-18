package es.gossan.intranet.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.intranet.app.mapper.BolsasMKRAMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@Component("bolsasMKRAService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class BolsasMKRAService extends BasicServiceImpl<BolsasMKRADTO, BolsasMKRAMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -8737040418509778532L;

    public BolsasMKRAService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(BolsasMKRAMapper dao) {
        super.setDao(dao);
    }

    public List<BolsasMKRADTO> bolsasPlanTarifDescuento(DescuLlamadaMKRADTO entity) throws BusinessException, RuleException {
        try {
            return this.getDao().bolsasPlanTarifDescuento(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
