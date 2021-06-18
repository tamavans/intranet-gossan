package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("acumuladoRADAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AcumuladoRAMapper implements BaseMapperInterface<AcumuladoRADTO> {

    // SQL AREA
    private static final String SQL = "SELECT A.COD_TIPLLAMADA, T.DES_TIPLLAMADA, F.DES_FRANHORASOC, A.NUM_LLAMADAS, A.NUM_CONEXIONES, A.NUM_SEGUNDOS, A.DUR_LLAMADA2, A.IMP_LLAMADA FROM RA_ACUMULADO A LEFT JOIN RA_TIPLLAMADA T ON (A.COD_TIPLLAMADA = T.COD_TIPLLAMADA) LEFT JOIN RA_DESFRANHORASOC F ON (A.COD_FRANHORASOC = F.COD_FRANHORASOC)";

    // MAPPERS
    private static final RowMapper<AcumuladoRADTO> MAP_LIST_RESULT = (rs, index) -> {
        AcumuladoRADTO dto = new AcumuladoRADTO();

        dto.setTipoLlamada(new TipLlamadaRADTO(rs.getLong("COD_TIPLLAMADA")));
        dto.getTipoLlamada().setName(rs.getString("DES_TIPLLAMADA"));
        dto.setFrajaHoraria(new DesFranHorAsocRADTO());
        dto.getFrajaHoraria().setName(rs.getString("DES_FRANHORASOC"));
        dto.setNumLlamadas(rs.getLong("NUM_LLAMADAS"));
        dto.setNumConexiones(rs.getLong("NUM_CONEXIONES"));
        dto.setNumSegundos(rs.getLong("NUM_SEGUNDOS"));
        dto.setDurLlamadas2(rs.getLong("DUR_LLAMADA2"));
        dto.setImpLlamada(rs.getDouble("IMP_LLAMADA"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public AcumuladoRADTO getById(AcumuladoRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(AcumuladoRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(AcumuladoRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(AcumuladoRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<AcumuladoRADTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<AcumuladoRADTO> find(AcumuladoRADTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);
        sql.append(SQLToken.WHERE);
        sql.append(1).append(SQLToken.IGUAL).append(1);

        if (criteria.getCodCliente() != null) {
            sql.append(SQLToken.AND);
            sql.append("A.COD_CLIENTE").append(SQLToken.IGUAL).append(criteria.getCodCliente());
        }

        if (criteria.getCodPeriodo() != null) {
            sql.append(SQLToken.AND);
            sql.append("A.COD_PERIODO").append(SQLToken.IGUAL).append(criteria.getCodPeriodo());
        }

        if (criteria.getCodAbonado() != null) {
            sql.append(SQLToken.AND);
            sql.append("A.COD_ABONADO").append(SQLToken.IGUAL).append(criteria.getCodAbonado());
        }

        sql.append(SQLToken.ORDER_BY).append("F.DES_FRANHORASOC");

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }
}
