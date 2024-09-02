package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.intranet.app.mapper.CanceladoCOMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("canceladoCOService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class CanceladoCOService extends BasicServiceImpl<CanceladoCODTO, CanceladoCOMapper> {

    private static final long serialVersionUID = -3938407792147165062L;

    public CanceladoCOService() {
        // No hacemos nada
    }

    @Override
    @Autowired(required = true)
    public void setDao(CanceladoCOMapper dao) {
        super.setDao(dao);
    }

}
