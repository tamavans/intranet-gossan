package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("penalizacionAbonadoCCDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class PenalizacionAbonadoCCMapper implements BaseMapperInterface<PenalizacionAbonadoCCDTO> {

    // SQL AREA
    // Param 1 COD_ABONADO
    public static final String SQL_CONSULTA_ABONADO_PENALIZACION = "SELECT AP.COD_ABONADO, AP.FEC_DESDE, P.NUM_DURACION, P.IND_TIPO FROM CC_ABONADOS_PENALIZACIONES AP INNER JOIN CC_PENALIZACIONES P ON (AP.COD_PENALIZACION = P.COD_PENALIZACION)";

    // MAPPERS
    private static final RowMapper<PenalizacionAbonadoCCDTO> MAP_LIST_RESULT = (rs, index) -> {
        PenalizacionAbonadoCCDTO dto = new PenalizacionAbonadoCCDTO();

        dto.setCodAbonado(rs.getLong("COD_ABONADO"));
        dto.setFecDesde(rs.getDate("FEC_DESDE"));
        dto.setPenalizacion(new PenalizacionCCDTO());
        dto.getPenalizacion().setNumDuracion(rs.getLong("NUM_DURACION"));
        dto.setIndTipo(rs.getInt("IND_TIPO"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public PenalizacionAbonadoCCDTO getById(PenalizacionAbonadoCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(PenalizacionAbonadoCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(PenalizacionAbonadoCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(PenalizacionAbonadoCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<PenalizacionAbonadoCCDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<PenalizacionAbonadoCCDTO> find(PenalizacionAbonadoCCDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL_CONSULTA_ABONADO_PENALIZACION);
        sql.append(SQLToken.WHERE);
        sql.append("1");
        sql.append(SQLToken.IGUAL);
        sql.append("1");

        if (criteria.getCodAbonado() != null) {
            sql.append(SQLToken.AND);
            sql.append("AP.COD_ABONADO");
            sql.append(SQLToken.IGUAL);
            sql.append(criteria.getCodAbonado());
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }
}
