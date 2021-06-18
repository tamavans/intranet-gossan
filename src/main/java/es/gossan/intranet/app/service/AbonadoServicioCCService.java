package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.intranet.app.mapper.AbonadoServicioCCMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("abonadoServicioCCService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadoServicioCCService extends BasicServiceImpl<AbonadoServicioCCDTO, AbonadoServicioCCMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -9045009978978724275L;

    public AbonadoServicioCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(AbonadoServicioCCMapper dao) {
        super.setDao(dao);
    }
}
