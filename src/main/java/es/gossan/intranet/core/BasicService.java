package es.gossan.intranet.core;

import java.io.Serializable;
import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

/**
 * 
 * @author jmsanchezmartagon
 * 
 * @param <E>
 * @param <DAO>
 */
public interface BasicService<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends Serializable {

    void init();

    E create(E entity) throws BusinessException, RuleException;

    void delete(E entity) throws BusinessException, RuleException;

    E modify(E entity) throws BusinessException, RuleException;

    E findById(E dto) throws BusinessException, RuleException;

    List<E> findAll() throws BusinessException, RuleException;

    List<E> find(E dto) throws BusinessException, RuleException;
}