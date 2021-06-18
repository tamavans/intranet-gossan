package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.intranet.app.mapper.CarteraCOMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("carteraCOService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class CarteraCOService extends BasicServiceImpl<CarteraCODTO, CarteraCOMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -1996335840741268250L;

    public CarteraCOService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(CarteraCOMapper dao) {
        super.setDao(dao);
    }

}
