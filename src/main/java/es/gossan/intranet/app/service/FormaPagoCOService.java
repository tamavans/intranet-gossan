package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.intranet.app.mapper.FormaPagoCOMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("formaPagoCOService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FormaPagoCOService extends BasicServiceImpl<FormaPagoCODTO, FormaPagoCOMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -1996335840741268250L;

    public FormaPagoCOService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(FormaPagoCOMapper dao) {
        super.setDao(dao);
    }

}
