package es.gossan.intranet.sec.service;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.sec.mapper.UserIntranetMapper;

@Component("userIntranetService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class UserIntranetService implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -7169882820788676590L;

    private UserIntranetMapper dao;

    public UserIntranetService() {
    }

    @Autowired(required = true)
    public void setDao(UserIntranetMapper dao) {
        this.dao = dao;
    }

    public UserIntranetDTO create(UserIntranetDTO entity) throws BusinessException, RuleException {
        try {
            this.dao.save(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
        return entity;
    }

    public void delete(UserIntranetDTO entity) throws BusinessException, RuleException {
        try {
            this.dao.delete(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    public UserIntranetDTO modify(String oldUserName, UserIntranetDTO dto) throws BusinessException, RuleException {
        try {
            this.dao.update(oldUserName, dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
        return dto;
    }

    public List<UserIntranetDTO> find(UserIntranetDTO dto) throws BusinessException, RuleException {
        try {
            return this.dao.find(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }
}
