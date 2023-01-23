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

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("facturaBIDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class FacturaBIMapper implements BaseMapperInterface<FacturaBIDTO> {

    // SQL AREA
    private static final String SQL = "SELECT F.ACUM_IVA, F.NUM_FACTURA, F.NUM_FACTINTERNO, F.TIP_DOCUM, F.FEC_EMISION, F.FEC_VENCIMIENTO, F.TOT_FACTURA, F.IND_FORMAPAGO, F.TXT_NUMFORMATOPAGO, F.IND_PACOBROS, F.COD_NUM_SERIE FROM BI_FACTURA F WHERE F.TIP_DOCUM IN (5, 6, 2)";
    private static final String SQL_ORDER = " ORDER BY F.FEC_EMISION DESC, F.NUM_FACTINTERNO DESC";
    // Param 1 NUM_FACTINTERNO
    // Param 2 COD_CLIENTE
    private static final String SQL_PAGO_FACTURA = "SELECT F.ACUM_IVA, F.NUM_FACTURA, F.NUM_FACTINTERNO, F.TIP_DOCUM, F.FEC_EMISION, F.FEC_VENCIMIENTO, F.TOT_FACTURA, F.IND_FORMAPAGO, F.TXT_NUMFORMATOPAGO, F.IND_PACOBROS, F.COD_NUM_SERIE FROM BI_FACTURA F WHERE F.NUM_FACTINTERNO = ? AND F.COD_CLIENTE = ? AND F.TIP_DOCUM IN(5,2)";
    // Param 1 COD_CLIENTE
    private static final String SQL_ULTIMA_FACTURA_CARGO = "SELECT ACUM_IVA, NUM_FACTURA, NUM_FACTINTERNO, TIP_DOCUM, FEC_EMISION, FEC_VENCIMIENTO, TOT_FACTURA, IND_FORMAPAGO, TXT_NUMFORMATOPAGO, IND_PACOBROS, COD_NUM_SERIE FROM BI_FACTURA WHERE COD_CLIENTE = :1 AND TIP_DOCUM <> 6 ORDER BY FEC_EMISION DESC";

    // MAPPERS
    private static final RowMapper<FacturaBIDTO> MAP_LIST_RESULT = (rs, index) -> {
        FacturaBIDTO dto = new FacturaBIDTO();

        dto.setAcumIva(rs.getDouble("ACUM_IVA"));
        dto.setNumFacturaObject(rs.getString("NUM_FACTURA"));
        dto.setId(rs.getLong("NUM_FACTINTERNO"));
        dto.setTipDocum(rs.getLong("TIP_DOCUM"));
        dto.setFecEmision(rs.getDate("FEC_EMISION"));
        dto.setFecVencimiento(rs.getDate("FEC_VENCIMIENTO"));
        dto.setTotFactura(rs.getDouble("TOT_FACTURA"));
        dto.setIndFormapago(rs.getLong("IND_FORMAPAGO"));
        dto.setTxtNumformatopago(rs.getString("TXT_NUMFORMATOPAGO"));
        dto.setIndPacobros(rs.getInt("IND_PACOBROS"));
        dto.setNumSerieBIDTO(new NumSerieBIDTO(rs.getLong("COD_NUM_SERIE")));

        return dto;
    };

    private static final ResultSetExtractor<FacturaBIDTO> MAP_SINGLE_RESULT = (rs) -> {
        FacturaBIDTO dto = null;
        if (rs.next()) {
            dto = new FacturaBIDTO();

            dto.setAcumIva(rs.getDouble("ACUM_IVA"));
            dto.setNumFacturaObject(rs.getString("NUM_FACTURA"));
            dto.setId(rs.getLong("NUM_FACTINTERNO"));
            dto.setTipDocum(rs.getLong("TIP_DOCUM"));
            dto.setFecEmision(rs.getDate("FEC_EMISION"));
            dto.setFecVencimiento(rs.getDate("FEC_VENCIMIENTO"));
            dto.setTotFactura(rs.getDouble("TOT_FACTURA"));
            dto.setIndFormapago(rs.getLong("IND_FORMAPAGO"));
            dto.setTxtNumformatopago(rs.getString("TXT_NUMFORMATOPAGO"));
            dto.setIndPacobros(rs.getInt("IND_PACOBROS"));
            dto.setNumSerieBIDTO(new NumSerieBIDTO(rs.getLong("COD_NUM_SERIE")));
        }
        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public FacturaBIDTO getById(FacturaBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(FacturaBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(FacturaBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(FacturaBIDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<FacturaBIDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<FacturaBIDTO> find(FacturaBIDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);

        if (criteria.getCodCliente() != null) {
            sql.append(SQLToken.AND);
            sql.append("F.COD_CLIENTE").append(SQLToken.IGUAL).append(criteria.getCodCliente());
        }

        if (criteria.getIndPacobros() != null) {
            sql.append(SQLToken.AND);
            sql.append("F.IND_PACOBROS").append(SQLToken.IGUAL).append(criteria.getIndPacobros());
        }

        if (criteria.getIndPacontable() != null) {
            sql.append(SQLToken.AND);
            sql.append("F.IND_PACONTABLE").append(SQLToken.IGUAL).append(criteria.getIndPacontable());
        }

        if (criteria.getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("F.NUM_FACTINTERNO").append(SQLToken.IGUAL).append(criteria.getId());
        }

        sql.append(SQL_ORDER);

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }

    public FacturaBIDTO pagoFactura(FacturaBIDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_PAGO_FACTURA, MAP_SINGLE_RESULT, dto.getId(), dto.getClienteDTO().getId());
    }

    public FacturaBIDTO ultimaFacturaCargo(FacturaBIDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_ULTIMA_FACTURA_CARGO, MAP_SINGLE_RESULT, dto.getClienteDTO().getId());
    }
}
