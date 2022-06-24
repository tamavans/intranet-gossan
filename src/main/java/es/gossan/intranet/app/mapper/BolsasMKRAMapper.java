package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("bolsasMKRADAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class BolsasMKRAMapper implements BaseMapperInterface<BolsasMKRADTO> {

    private static final int TIP_VALOR_BOLSA_BAJADA_VELOCIDAD_CORTA_NO_FACTURA = 18;

    // SQL AREA
    // Param 1 COD_PLANTARIF
    // Param 2 COD_PATRON_DESCUENTO
    private static final String SQL_BOLSAS_PLANTARIF_DESCUENTO = "SELECT DISTINCT (B.COD_BOLSA) COD_BOLSA, D.TIP_VALOR, V.TXT_VALUE, B.NUM_MINUTOS, B.TXT_WEB FROM RA_MK_BOLSAS B INNER JOIN RA_MK_DESCULLAMADA D ON (D.COD_BOLSA = B.COD_BOLSA) LEFT JOIN RA_MK_TIP_VALOR V ON (D.TIP_VALOR = V.COD_TIP_VALOR)";

    // MAPPERS
    private static final RowMapper<BolsasMKRADTO> MAP_LIST_RESULT_BOLSAS_PLANTARIF_DESCUENTO = (rs, index) -> {
        BolsasMKRADTO dto = new BolsasMKRADTO();

        dto.setId(rs.getLong("COD_BOLSA"));
        dto.setNumMinutos(rs.getLong("NUM_MINUTOS"));
        dto.setTxtWeb(rs.getString("TXT_WEB"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public BolsasMKRADTO getById(BolsasMKRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(BolsasMKRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(BolsasMKRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(BolsasMKRADTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<BolsasMKRADTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<BolsasMKRADTO> find(BolsasMKRADTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    public List<BolsasMKRADTO> bolsasPlanTarifDescuento(DescuLlamadaMKRADTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL_BOLSAS_PLANTARIF_DESCUENTO);

        sql.append(SQLToken.WHERE);
        sql.append("D.TIP_VALOR").append(SQLToken.DIFERENTE).append(TIP_VALOR_BOLSA_BAJADA_VELOCIDAD_CORTA_NO_FACTURA);

        if (criteria.getPlanTarif() != null && criteria.getPlanTarif().getCodPlantarif() != null) {
            sql.append(SQLToken.AND);
            sql.append("D.COD_PLANTARIF").append(SQLToken.IGUAL).append(criteria.getPlanTarif().getCodPlantarif());
        }

        if (criteria.getListCodPatronDescuento() != null && !criteria.getListCodPatronDescuento().isEmpty()) {
            sql.append(SQLToken.AND);
            sql.append("D.COD_PATRON_DESCUENTO").append(SQLToken.IN).append("(-1");

            for (Long loop : criteria.getListCodPatronDescuento()) {
                sql.append(",").append(loop);
            }

            sql.append(")");
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT_BOLSAS_PLANTARIF_DESCUENTO);
    }
}
