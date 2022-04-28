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

import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("carteraCODAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class CarteraCOMapper implements BaseMapperInterface<CarteraCODTO> {

    // SQL AREA
    private static final String SQL = "SELECT CA.IMP_DEBE FROM CO_CARTERA CA";

    // MAPPERS
    private static final RowMapper<CarteraCODTO> MAP_LIST_RESULT = (rs, index) -> {
        CarteraCODTO dto = new CarteraCODTO();

        dto.setImpDebe(rs.getDouble("IMP_DEBE"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public CarteraCODTO getById(CarteraCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(CarteraCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(CarteraCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(CarteraCODTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<CarteraCODTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<CarteraCODTO> find(CarteraCODTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();

        sql.append(SQL);
        sql.append(SQLToken.WHERE);
        sql.append(1).append(SQLToken.IGUAL).append(1);

        if (criteria.getFactura() != null && criteria.getFactura().getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("CA.NUM_FACTINTERNO").append(SQLToken.IGUAL).append("?");
            args.add(criteria.getFactura().getId());
        }

        return jdbcTemplate.query(sql.toString(), args.toArray(), MAP_LIST_RESULT);
    }
}
