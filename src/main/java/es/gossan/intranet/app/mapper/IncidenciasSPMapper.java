package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("incidenciasSPDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class IncidenciasSPMapper implements BaseMapperInterface<IncidenciasSPDTO> {

    // SQL AREA
    private static final String SQL = "SELECT I.COD_INCIDENCIA, I.NUM_FACTINTERNO FROM SP_INCIDENCIAS I";
    private static final String SQL_FACTURAS_IMPAGADAS = "SELECT I.COD_INCIDENCIA, I.NUM_FACTINTERNO FROM SP_INCIDENCIAS I INNER JOIN SP_INCIDENCIAS_PASOS IP ON (I.COD_INCIDENCIA = IP.COD_INCIDENCIA) WHERE I.NUM_FACTINTERNO IS NOT NULL AND I.COD_CLIENTE = :1 AND IP.COD_SEQ = (SELECT MAX (SUB.COD_SEQ) FROM SP_INCIDENCIAS_PASOS SUB WHERE SUB.COD_INCIDENCIA = IP.COD_INCIDENCIA) AND IP.IND_ESTADO <> 2 AND (IP.COD_TIPO = 9000000 OR IP.COD_TIPO = 9000001) ORDER BY I.COD_INCIDENCIA DESC";
    private static final String SQL_INCIDENCIAS_DE_FACTURAS = "SELECT I.COD_INCIDENCIA, I.NUM_FACTINTERNO FROM SP_INCIDENCIAS I WHERE I.NUM_FACTINTERNO IS NOT NULL AND I.COD_INCIDENCIA = :1 AND I.COD_CLIENTE = :2";

    // MAPPERS
    private static final RowMapper<IncidenciasSPDTO> MAP_LIST_RESULT = (rs, index) -> {
        IncidenciasSPDTO dto = new IncidenciasSPDTO();

        dto.setId(rs.getLong("COD_INCIDENCIA"));
        dto.setFactura(new FacturaBIDTO(rs.getLong("NUM_FACTINTERNO")));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public IncidenciasSPDTO getById(IncidenciasSPDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(IncidenciasSPDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(IncidenciasSPDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(IncidenciasSPDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<IncidenciasSPDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<IncidenciasSPDTO> find(IncidenciasSPDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);

        if (criteria.getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("I.COD_INCIDENCIA").append(SQLToken.IGUAL).append(criteria.getId());
        }

        if (criteria.getCliente() != null && criteria.getCliente().getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("I.COD_CLIENTE").append(SQLToken.IGUAL).append(criteria.getCliente().getId());
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }

    public List<IncidenciasSPDTO> facturasImpagadas(IncidenciasSPDTO criteria) throws DataAccessException {
        return jdbcTemplate.query(SQL_FACTURAS_IMPAGADAS, MAP_LIST_RESULT, criteria.getCliente().getId());
    }

    public List<IncidenciasSPDTO> incidenciasDeFacturas(IncidenciasSPDTO criteria) throws DataAccessException {
        return jdbcTemplate.query(SQL_INCIDENCIAS_DE_FACTURAS, MAP_LIST_RESULT, criteria.getId(), criteria.getCliente().getId());
    }
}
