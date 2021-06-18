package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("periodosBIDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class PeriodosBIMapper implements BaseMapperInterface<PeriodosBIDTO> {

    // SQL AREA
    // Param 1 COD_ABONADO
    private static final String SQL_PERIODOS_ABONADO = "SELECT COD_PERIODO, FEC_DESDE, FEC_HASTA FROM BI_PERIODOS WHERE COD_PERIODO IN (SELECT DISTINCT (COD_PERIODO) FROM RA_ACUMULADO WHERE COD_ABONADO = ?) AND FEC_DESDE < SYSDATE ORDER BY FEC_DESDE DESC";

    // MAPPERS
    private static final RowMapper<PeriodosBIDTO> MAP_LIST_RESULT = (rs, index) -> {
        PeriodosBIDTO dto = new PeriodosBIDTO();

        dto.setId(rs.getLong("COD_PERIODO"));
        dto.setFecDesde(rs.getDate("FEC_DESDE"));
        dto.setFecHasta(rs.getDate("FEC_HASTA"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public PeriodosBIDTO getById(PeriodosBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(PeriodosBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(PeriodosBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(PeriodosBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<PeriodosBIDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<PeriodosBIDTO> find(PeriodosBIDTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    public List<PeriodosBIDTO> periodosAbonado(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_PERIODOS_ABONADO, MAP_LIST_RESULT, dto.getId());
    }
}
