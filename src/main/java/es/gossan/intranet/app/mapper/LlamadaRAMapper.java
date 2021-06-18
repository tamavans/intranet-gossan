package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("llamadaRADAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class LlamadaRAMapper implements BaseMapperInterface<LlamadaRADTO> {

    // SQL AREA
    private static final String SQL = "SELECT L.NUM_LLAMANTE, L.NUM_LLAMADO, L.FEC_INILLAMADA, L.DUR_LLAMADA, L.DUR_LLAMADA2, L.DES_DESTINO, L.IMP_NETO, L.COD_TIPLLAMADA, T.DES_TIPLLAMADA, F.DES_FRANHORASOC FROM RA_LLAMADA L LEFT JOIN RA_TIPLLAMADA T ON (L.COD_TIPLLAMADA = T.COD_TIPLLAMADA) LEFT JOIN RA_DESFRANHORASOC F ON (L.COD_FRANJAHORARIA = F.COD_FRANHORASOC)";

    // MAPPERS
    private static final RowMapper<LlamadaRADTO> MAP_LIST_RESULT = (rs, index) -> {
        LlamadaRADTO dto = new LlamadaRADTO();

        dto.setNumLlamante(rs.getString("NUM_LLAMANTE"));
        dto.setNumLlamado(rs.getString("NUM_LLAMADO"));
        dto.setFecInillamada(rs.getDate("FEC_INILLAMADA"));
        dto.setDurLlamada(rs.getString("DUR_LLAMADA"));
        dto.setDurLlamada2(rs.getDouble("DUR_LLAMADA2"));
        dto.setDesDestino(rs.getString("DES_DESTINO"));
        dto.setImpNeto(rs.getDouble("IMP_NETO"));
        dto.setTipoLlamada(new TipLlamadaRADTO(rs.getLong("COD_TIPLLAMADA")));
        dto.getTipoLlamada().setName(rs.getString("DES_TIPLLAMADA"));
        dto.setFranjaHoraria(new DesFranHorAsocRADTO());
        dto.getFranjaHoraria().setName(rs.getString("DES_FRANHORASOC"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public LlamadaRADTO getById(LlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(LlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(LlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(LlamadaRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<LlamadaRADTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<LlamadaRADTO> find(LlamadaRADTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);
        sql.append(SQLToken.WHERE);
        sql.append(1).append(SQLToken.IGUAL).append(1);

        if (criteria.getCodCliente() != null) {
            sql.append(SQLToken.AND);
            sql.append("L.COD_CLIENTE").append(SQLToken.IGUAL).append(criteria.getCodCliente());
        }

        if (criteria.getCodPeriodo() != null) {
            sql.append(SQLToken.AND);
            sql.append("L.COD_PERIODO").append(SQLToken.IGUAL).append(criteria.getCodPeriodo());
        }

        if (criteria.getCodAbonado() != null) {
            sql.append(SQLToken.AND);
            sql.append("L.COD_ABONADO").append(SQLToken.IGUAL).append(criteria.getCodAbonado());
        }

        sql.append(SQLToken.ORDER_BY).append("L.FEC_INILLAMADA");

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }
}
