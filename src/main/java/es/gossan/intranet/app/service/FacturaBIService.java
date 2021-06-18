package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.intranet.app.mapper.FacturaBIMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessException;

@Component("facturaBIService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FacturaBIService extends BasicServiceImpl<FacturaBIDTO, FacturaBIMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -7601387446379881824L;

    public FacturaBIService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(FacturaBIMapper dao) {
        super.setDao(dao);
    }

    public FacturaBIDTO pagoFactura(FacturaBIDTO dto) throws BusinessException {
        try {
            return getDao().pagoFactura(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public FacturaBIDTO ultimaFacturaCargo(FacturaBIDTO dto) throws BusinessException {
        try {
            return getDao().ultimaFacturaCargo(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
