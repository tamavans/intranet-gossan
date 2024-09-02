package es.gossan.intranet.app.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("canceladoCODAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class CanceladoCOMapper implements BaseMapperInterface<CanceladoCODTO> {

    // SQL AREA
    private static final String SQL = "SELECT CA.IMP_DEBE FROM CO_CANCELADO CA";

    // MAPPERS
    private static final RowMapper<CanceladoCODTO> MAP_LIST_RESULT = (rs, index) -> {
        CanceladoCODTO dto = new CanceladoCODTO();

        dto.setImpDebe(rs.getDouble("IMP_DEBE"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public CanceladoCODTO getById(CanceladoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(CanceladoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(CanceladoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(CanceladoCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<CanceladoCODTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<CanceladoCODTO> find(CanceladoCODTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();

        sql.append(SQL);
        sql.append(SQLToken.WHERE);
        sql.append(1).append(SQLToken.IGUAL).append(1);

        if (criteria.getNumFacInterno() != null) {
            sql.append(SQLToken.AND);
            sql.append("CA.NUM_FACTINTERNO").append(SQLToken.IGUAL).append("?");
            args.add(criteria.getNumFacInterno());
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT, args.toArray());
    }
}
