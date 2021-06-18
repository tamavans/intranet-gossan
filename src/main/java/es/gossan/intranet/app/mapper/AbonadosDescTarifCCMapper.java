package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("abonadosDescTarifCCDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadosDescTarifCCMapper implements BaseMapperInterface<AbonadosDescTarifCCDTO> {

    // SQL AREA
    private static final String SQL = "SELECT COD_DESCULLAM FROM CC_ABONADOS_DESC_TARIF";

    // MAPPERS
    private static final RowMapper<AbonadosDescTarifCCDTO> MAP_LIST_RESULT = (rs, index) -> {
        AbonadosDescTarifCCDTO dto = new AbonadosDescTarifCCDTO();

        dto.setDescuento(new PatDescuLlamMKRADTO());
        dto.getDescuento().setId(rs.getLong("COD_DESCULLAM"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public AbonadosDescTarifCCDTO getById(AbonadosDescTarifCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(AbonadosDescTarifCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(AbonadosDescTarifCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(AbonadosDescTarifCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<AbonadosDescTarifCCDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<AbonadosDescTarifCCDTO> find(AbonadosDescTarifCCDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);

        sql.append(SQLToken.WHERE);
        sql.append("1").append(SQLToken.IGUAL).append("1");

        if (criteria.getAbonado() != null & criteria.getAbonado().getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("COD_ABONADO").append(SQLToken.IGUAL).append(criteria.getAbonado().getId());
        }

        if (criteria.getAbonado() != null & criteria.getAbonado().getCodSec() != null) {
            sql.append(SQLToken.AND);
            sql.append("COD_SEC").append(SQLToken.IGUAL).append(criteria.getAbonado().getCodSec());
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }
}
