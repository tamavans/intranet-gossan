package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.intranet.app.mapper.PenalizacionAbonadoCCMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("penalizacionAbonadoCCService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class PenalizacionAbonadoCCService extends BasicServiceImpl<PenalizacionAbonadoCCDTO, PenalizacionAbonadoCCMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -9045009978978724275L;

    public PenalizacionAbonadoCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(PenalizacionAbonadoCCMapper dao) {
        super.setDao(dao);
    }
}
