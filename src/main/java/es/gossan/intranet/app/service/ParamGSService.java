package es.gossan.intranet.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.mapper.ParamGSMapper;
import es.gossan.intranet.core.BasicServiceImpl;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@Component("paramGSService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ParamGSService extends BasicServiceImpl<ParamGSDTO, ParamGSMapper> {

    /**
     * 
     */
    private static final long serialVersionUID = -5838922242313994054L;

    public ParamGSService() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(ParamGSMapper dao) {
        super.setDao(dao);
    }

    public ParamGSDTO obtenerParametro(FinalParamGSEnum param) throws BusinessException {
        try {
            return this.findById(new ParamGSDTO(param.getKey()));
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public ParamGSDTO obtenerParametro(String param) throws BusinessException {
        try {
            return this.findById(new ParamGSDTO(param));
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}
