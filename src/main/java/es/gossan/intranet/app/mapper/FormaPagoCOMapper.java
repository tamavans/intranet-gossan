package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("formaPagoCODAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FormaPagoCOMapper implements BaseMapperInterface<FormaPagoCODTO> {

    // SQL AREA
    private static final String SQL = "SELECT FP.IND_TIPO FROM CO_FORMAPAGO FP";

    // MAPPERS
    @SuppressWarnings("unused")
    private static final RowMapper<FormaPagoCODTO> MAP_LIST_RESULT = (rs, index) -> {
        FormaPagoCODTO dto = new FormaPagoCODTO();

        return dto;
    };

    private static final ResultSetExtractor<FormaPagoCODTO> MAP_SINGLE_RESULT = (rs) -> {
        FormaPagoCODTO dto = null;
        if (rs.next()) {
            dto = new FormaPagoCODTO();
            dto.setIndTipo(rs.getInt("IND_TIPO"));
        }
        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public FormaPagoCODTO getById(FormaPagoCODTO dto) throws DataAccessException {
        StringBuffer sql = new StringBuffer();

        sql.append(SQL);
        sql.append(SQLToken.WHERE);
        sql.append("FP.COD_FORMAPAGO").append(SQLToken.IGUAL).append(dto.getId());

        return jdbcTemplate.query(sql.toString(), MAP_SINGLE_RESULT);
    }

    @Override
    public void save(FormaPagoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(FormaPagoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(FormaPagoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<FormaPagoCODTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<FormaPagoCODTO> find(FormaPagoCODTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }
}
