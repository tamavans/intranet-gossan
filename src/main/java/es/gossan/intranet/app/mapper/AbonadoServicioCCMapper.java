package es.gossan.intranet.app.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("abonadoServicioCCDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadoServicioCCMapper implements BaseMapperInterface<AbonadoServicioCCDTO> {

    // SQL AREA
    // Param 1 COD_ABONADO
    public static final String SQL_SERVICIOS_OPCIONAL = "SELECT ASE.COD_ABONADO, S.TXT_SERVICIO, ASE.FEC_DESDE, ASE.FEC_HASTA FROM CC_ABONADO_SERVICIO ASE LEFT JOIN MK_SERVICIOS S ON ASE.COD_SERVICIO = S.COD_SERVICIO";

    // MAPPERS
    private static final RowMapper<AbonadoServicioCCDTO> MAP_LIST_RESULT = (rs, index) -> {
        AbonadoServicioCCDTO dto = new AbonadoServicioCCDTO();

        dto.setAbonado(new AbonadosCCDTO(rs.getLong("COD_ABONADO")));
        dto.setServicio(new ServiciosMKDTO());
        dto.getServicio().setName(rs.getString("TXT_SERVICIO"));
        dto.setFecDesde(rs.getDate("FEC_DESDE"));
        dto.setFecHasta(rs.getDate("FEC_HASTA"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public AbonadoServicioCCDTO getById(AbonadoServicioCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void save(AbonadoServicioCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(AbonadoServicioCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(AbonadoServicioCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<AbonadoServicioCCDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<AbonadoServicioCCDTO> find(AbonadoServicioCCDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL_SERVICIOS_OPCIONAL);
        sql.append(SQLToken.WHERE);
        sql.append("1").append(SQLToken.IGUAL).append("1");

        /**
         * Obtenermo el último cod_sec
         */
        if (criteria.getServicio() == null || criteria.getServicio().getId() != -999) {
            sql.append(SQLToken.AND);
            sql.append(
                    "ASE.COD_SEC = (SELECT MAX (ASE_.COD_SEC) FROM CC_ABONADO_SERVICIO ASE_ WHERE ASE_.COD_ABONADO = ASE.COD_ABONADO AND ASE_.COD_SERVICIO = ASE.COD_SERVICIO)");
        }

        if (criteria.getAbonado() != null && criteria.getAbonado().getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("ASE.COD_ABONADO").append(SQLToken.IGUAL).append(criteria.getAbonado().getId());
        }

        if (criteria.isVigente()) {
            sql.append(SQLToken.AND);
            sql.append("TRUNC (SYSDATE)").append(SQLToken.BETWEEN).append("ASE.FEC_DESDE").append(SQLToken.AND)
                    .append("NVL (ASE.FEC_HASTA, SYSDATE)");
        }

        if (criteria.getServicio() != null && criteria.getServicio().getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("ASE.COD_SERVICIO").append(SQLToken.IGUAL).append(criteria.getServicio().getId());
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }
}
