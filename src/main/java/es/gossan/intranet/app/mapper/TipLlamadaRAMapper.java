package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("tipLlamadaRADAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class TipLlamadaRAMapper implements BaseMapperInterface<TipLlamadaRADTO> {

    // SQL AREA
    private static final String SQL = "SELECT COD_TIPLLAMADA, DES_TIPLLAMADA FROM RA_TIPLLAMADA";

    // MAPPERS
    private static final RowMapper<TipLlamadaRADTO> MAP_LIST_RESULT = (rs, index) -> {
        TipLlamadaRADTO dto = new TipLlamadaRADTO();

        dto.setId(rs.getLong("COD_TIPLLAMADA"));
        dto.setName(rs.getString("DES_TIPLLAMADA"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public TipLlamadaRADTO getById(TipLlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(TipLlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(TipLlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(TipLlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<TipLlamadaRADTO> getAll() throws DataAccessException {
        return jdbcTemplate.query(SQL, MAP_LIST_RESULT);
    }

    @Override
    public List<TipLlamadaRADTO> find(TipLlamadaRADTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }
}
