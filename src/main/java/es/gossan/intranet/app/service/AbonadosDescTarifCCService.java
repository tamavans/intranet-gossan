package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.intranet.app.mapper.AbonadosDescTarifCCMapper;
import es.gossan.intranet.core.BasicServiceImpl;

@Component("abonadosDescTarifCCService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadosDescTarifCCService extends BasicServiceImpl<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -1295698832129930540L;

    public AbonadosDescTarifCCService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(AbonadosDescTarifCCMapper dao) {
        super.setDao(dao);
    }
}
