package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.intranet.app.mapper.TipLlamadaRAMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("tipLlamadaRAService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class TipLlamadaRAService extends BasicServiceImpl<TipLlamadaRADTO, TipLlamadaRAMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = 7126073067413418970L;

    public void PeriodosCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(TipLlamadaRAMapper dao) {
        super.setDao(dao);
    }
}
