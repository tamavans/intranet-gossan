package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.intranet.app.mapper.AcumuladoRAMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("acumuladoRAService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AcumuladoRAService extends BasicServiceImpl<AcumuladoRADTO, AcumuladoRAMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -3060047479019444374L;

    public void PeriodosCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(AcumuladoRAMapper dao) {
        super.setDao(dao);
    }
}
