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

import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("facturaConceptoBIDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FacturaConceptoBIMapper implements BaseMapperInterface<FacturaConceptoBIDTO> {

    // SQL AREA
    private static final String SQL_PAGO_FACTURA = "SELECT DES_CONCEPTO, NUM_UNIDADES, IMP_CONCEPTO FROM BI_FACTURA_CONCEPTO  WHERE NUM_FACTINTERNO = ? AND TXT_RELACION IS NULL";

    // MAPPERS
    private static final RowMapper<FacturaConceptoBIDTO> MAP_LIST_RESULT = (rs, index) -> {
        FacturaConceptoBIDTO dto = new FacturaConceptoBIDTO();

        dto.setDesConcepto(rs.getString("DES_CONCEPTO"));
        dto.setNumUnidades(rs.getDouble("NUM_UNIDADES"));
        dto.setImpConcepto(rs.getDouble("IMP_CONCEPTO"));

        return dto;
    };

    @SuppressWarnings("unused")
    private static final ResultSetExtractor<FacturaConceptoBIDTO> MAP_SINGLE_RESULT = (rs) -> {
        FacturaConceptoBIDTO dto = null;
        if (rs.next()) {
            dto = new FacturaConceptoBIDTO();

            dto.setDesConcepto(rs.getString("DES_CONCEPTO"));
            dto.setNumUnidades(rs.getDouble("NUM_UNIDADES"));
            dto.setImpConcepto(rs.getDouble("IMP_CONCEPTO"));
        }
        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public FacturaConceptoBIDTO getById(FacturaConceptoBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(FacturaConceptoBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(FacturaConceptoBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(FacturaConceptoBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<FacturaConceptoBIDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<FacturaConceptoBIDTO> find(FacturaConceptoBIDTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    public List<FacturaConceptoBIDTO> pagoFactura(FacturaConceptoBIDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_PAGO_FACTURA, MAP_LIST_RESULT, dto.getFactura().getId());
    }
}
