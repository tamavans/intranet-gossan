package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.intranet.app.mapper.BolsasMinutosRAMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("bolsasMinutosRAService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class BolsasMinutosRAService extends BasicServiceImpl<BolsasMinutosRADTO, BolsasMinutosRAMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -1295698832129930540L;

    public BolsasMinutosRAService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(BolsasMinutosRAMapper dao) {
        super.setDao(dao);
    }
}
