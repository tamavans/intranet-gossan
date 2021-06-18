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

import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("paramGSDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ParamGSMapper implements BaseMapperInterface<ParamGSDTO> {

    // SQL AREA
    // Param 1 COD_ABONADO
    public static final String SQL = "SELECT ID, VALUE, TIPO ,TOKEN, DESCRIPCION FROM GS_PARAM";

    // MAPPERS
    private static final ResultSetExtractor<ParamGSDTO> MAP_SINGLE_RESULT = (rs) -> {
        ParamGSDTO dto = null;
        if (rs.next()) {
            dto = new ParamGSDTO();

            dto.setKey(rs.getString("ID"));
            dto.setValor(rs.getString("VALUE"));
            dto.setItipo(rs.getInt("TIPO"));
            dto.setToken(rs.getString("TOKEN"));
            dto.setDescripcion(rs.getString("DESCRIPCION"));
        }
        return dto;
    };

    private static final RowMapper<ParamGSDTO> MAP_LIST_RESULT = (rs, index) -> {
        ParamGSDTO dto = new ParamGSDTO();

        dto.setKey(rs.getString("ID"));
        dto.setValor(rs.getString("VALUE"));
        dto.setItipo(rs.getInt("TIPO"));
        dto.setToken(rs.getString("TOKEN"));
        dto.setDescripcion(rs.getString("DESCRIPCION"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public ParamGSDTO getById(ParamGSDTO dto) throws DataAccessException {
        return jdbcTemplate.query(new StringBuilder().append(SQL).append(SQLToken.WHERE).append("ID").append(SQLToken.IGUAL).append(":ID").toString(),
                MAP_SINGLE_RESULT, dto.getKey());
    }

    @Override
    public void save(ParamGSDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(ParamGSDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(ParamGSDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<ParamGSDTO> getAll() throws DataAccessException {
        return jdbcTemplate.query(SQL, MAP_LIST_RESULT);
    }

    @Override
    public List<ParamGSDTO> find(ParamGSDTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

}
