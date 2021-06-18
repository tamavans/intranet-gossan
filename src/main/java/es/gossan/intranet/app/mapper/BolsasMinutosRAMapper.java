package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("bolsasMinutosRADAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class BolsasMinutosRAMapper implements BaseMapperInterface<BolsasMinutosRADTO> {

    // SQL AREA
    private static final String SQL = "SELECT NUM_MINUTOSLIBRES_INICIAL, NUM_MINUTOSLIBERS_ACTUAL FROM RA_BOLSAS_MINUTOS";

    // MAPPERS
    private static final RowMapper<BolsasMinutosRADTO> MAP_LIST_RESULT = (rs, index) -> {
        BolsasMinutosRADTO dto = new BolsasMinutosRADTO();

        dto.setNumMinutoslibresInicial(rs.getLong("NUM_MINUTOSLIBRES_INICIAL"));
        dto.setNumMinutoslibersActual(rs.getLong("NUM_MINUTOSLIBERS_ACTUAL"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public BolsasMinutosRADTO getById(BolsasMinutosRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(BolsasMinutosRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(BolsasMinutosRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(BolsasMinutosRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<BolsasMinutosRADTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<BolsasMinutosRADTO> find(BolsasMinutosRADTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);

        sql.append(SQLToken.WHERE);
        sql.append("1").append(SQLToken.IGUAL).append("1");

        if (criteria.getCodCliente() != null) {
            sql.append(SQLToken.AND);
            sql.append("COD_CLIENTE").append(SQLToken.IGUAL).append(criteria.getCodCliente());
        }

        if (criteria.getCodPeriodo() != null) {
            sql.append(SQLToken.AND);
            sql.append("COD_PERIODO").append(SQLToken.IGUAL).append(criteria.getCodPeriodo());
        }

        // En el ID se está guardando el valor ajeano a RA_MK_BOLSAS
        if (criteria.getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("COD_BOLSA").append(SQLToken.IGUAL).append(criteria.getId());
        }

        if (criteria.getCodAbonado() != null) {
            sql.append(SQLToken.AND);
            sql.append("(").append("COD_ABONADO").append(SQLToken.IS).append(SQLToken.NULL).append(SQLToken.OR).append("COD_ABONADO")
                    .append(SQLToken.IGUAL).append("-1").append(SQLToken.OR).append("COD_ABONADO").append(SQLToken.IGUAL)
                    .append(criteria.getCodAbonado()).append(")");
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }
}
