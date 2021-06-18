package es.gossan.intranet.core;

import java.io.Serializable;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.BusinessInternalException;
import es.gossan.intranet.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BasicServiceImpl<E extends BasicDTO, DAO extends BaseMapperInterface<E>> implements BasicService<E, DAO>, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -6681723947008484747L;

    private DAO dao;

    public void setDao(DAO dao) {
        this.dao = dao;
    }

    public DAO getDao() {
        return this.dao;
    }
    
    @Override
    public void init() {

    }

    @Override
    public E create(E entity) throws BusinessException, RuleException {
        try {
            this.dao.save(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
        return entity;
    }

    @Override
    public void delete(E entity) throws BusinessException, RuleException {
        try {
            this.dao.delete(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    @Override
    public E modify(E entity) throws BusinessException, RuleException {
        try {
            this.dao.update(entity);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
        return entity;
    }

    @Override
    public E findById(E dto) throws BusinessException, RuleException {
        try {
            return this.dao.getById(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    @Override
    public List<E> findAll() throws BusinessException, RuleException {
        try {
            return this.dao.getAll();
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

    @Override
    public List<E> find(E dto) throws BusinessException, RuleException {
        try {
            return this.dao.find(dto);
        } catch (Exception daoe) {
            throw new BusinessException(daoe.getMessage(), daoe);
        }
    }

}
