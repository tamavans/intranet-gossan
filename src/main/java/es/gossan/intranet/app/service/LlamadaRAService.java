package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.intranet.app.mapper.LlamadaRAMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("llamadaRAService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class LlamadaRAService extends BasicServiceImpl<LlamadaRADTO, LlamadaRAMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -5273591548307178081L;

    public void PeriodosCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(LlamadaRAMapper dao) {
        super.setDao(dao);
    }
}
