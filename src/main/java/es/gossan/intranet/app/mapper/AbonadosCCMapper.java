package es.gossan.intranet.app.mapper;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.intranet.config.db.SQLToken;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("abonadosCCDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class AbonadosCCMapper implements BaseMapperInterface<AbonadosCCDTO> {

    // SQL AREA
    private static final String SQL = "SELECT AB.COD_CLIENTE, AB.COD_ABONADO, AB.COD_SEC, AB.TXT_TERMINAL, AB.COD_PROVISION, MKP.COD_PAQUETE, MKP.TXT_PAQUETE, RPL.COD_PLANTARIF, RPL.DES_PLANTARIF, TC.TXT_TIPO_CALLE, D.TXT_CALLE, D.COD_POSTAL, L.TXT_LOCALIDAD, P.TXT_PROVINCIA, PA.TXT_PAIS FROM CC_ABONADOS AB INNER JOIN CC_DIRECCION D ON (AB.COD_DIRECCION = D.COD_DIRECCION) INNER JOIN CC_TIPO_CALLE TC ON D.COD_TIPO_CALLE = TC.COD_TIPO_CALLE INNER JOIN GE_LOCALIDAD L ON D.COD_LOCALIDAD = L.COD_LOCALIDAD INNER JOIN GE_PROVINCIA P ON D.COD_PROVINCIA = P.COD_PROVINCIA INNER JOIN GE_PAIS PA ON PA.COD_PAIS = D.COD_PAIS LEFT JOIN MK_PAQUETES MKP ON AB.COD_PAQUETE = MKP.COD_PAQUETE LEFT JOIN RA_PLANTARIF RPL ON AB.COD_PLANTARIFARIO = RPL.COD_PLANTARIF WHERE AB.COD_SEC = (SELECT MAX (SAB.COD_SEC) FROM CC_ABONADOS SAB WHERE SAB.COD_ABONADO = AB.COD_ABONADO)";
    // Param 1 COD_CLIENTE
    private static final String SQL_EMAGINA_PROMO_TVPLUS_PLAN_FREE = "SELECT COUNT(1) AS TOTAL FROM CC_ABONADOS WHERE COD_CLIENTE = :1 AND FEC_DESDE <= SYSDATE AND COD_PAQUETE = 8020001";
    // Param 1 COD_CLIENTE
    // Param 2 COD_PAQUETE
    private static final String SQL_EMAGINA_PROMO_TVPLUS_PLAN_FREE_CONDICION_CONTRATACION = "SELECT COUNT(1) AS TOTAL FROM CC_ABONADOS WHERE COD_CLIENTE = :1 AND FEC_DESDE <= SYSDATE AND COD_PAQUETE";
    // Param 1 COD_CLIENTE
    private static final String SQL_ABONADOS_TELEFONIA = "SELECT A.COD_ABONADO, A.TXT_TERMINAL, PT.DES_PLANTARIF, A.FEC_BAJA FROM CC_ABONADOS A LEFT JOIN RA_PLANTARIF PT ON (A.COD_PLANTARIFARIO = PT.COD_PLANTARIF) WHERE A.COD_SEC = (SELECT MAX (B.COD_SEC) FROM CC_ABONADOS B WHERE B.COD_ABONADO = A.COD_ABONADO) AND ( A.TXT_TERMINAL LIKE '6%' OR A.TXT_TERMINAL LIKE '7%' OR A.TXT_TERMINAL LIKE '8%' OR A.TXT_TERMINAL LIKE '9%') AND COD_CLIENTE = ? ORDER BY TXT_TERMINAL DESC, FEC_BAJA ASC";
    // Param 1 COD_CLIENTE
    // Param 2 TXT_TERMINAL
    private static final String SQL_ABONADOS_CLIENTE_TXTTERMINAL_ORDER_FECBAJA = " SELECT COD_ABONADO FROM CC_ABONADOS AB WHERE AB.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_ABONADOS S WHERE S.COD_ABONADO = AB.COD_ABONADO) AND AB.COD_CLIENTE = :1 AND AB.TXT_TERMINAL LIKE :2 ORDER BY FEC_BAJA ASC";
    // Param 1 COD_ABONADO
    private static final String SQL_ABONADOS_COD_SEC_VIGENTES = "SELECT COD_ABONADO, COD_SEC, COD_DESCUENTOTARIFARIO, COD_PLANTARIFARIO FROM CC_ABONADOS WHERE FEC_DESDE <= SYSDATE AND (FEC_HASTA IS NULL OR FEC_HASTA >= SYSDATE) AND COD_ABONADO = :1";
    // Param 1 COD_ABONADO
    // Param 2 COD_CLIENTE
    private static final String SQL_ABONADO_ACTIVO_SIN_SUSPENSION_FELIX = "SELECT COUNT (1) AS TOTAL FROM CC_ABONADOS A WHERE COD_ABONADO = :COD_ABONADO AND A.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_ABONADOS S WHERE S.COD_ABONADO = A.COD_ABONADO) AND COD_CLIENTE = :COD_CLIENTE AND COD_PROVISION = 1 AND FEC_BAJA IS NULL AND (SELECT COUNT (1) FROM CC_ABONADO_SERVICIO ABS WHERE ABS.COD_ABONADO = A.COD_ABONADO AND ABS.COD_SERVICIO = -999 AND ( TRUNC (ABS.FEC_DESDE) >= TRUNC (SYSDATE) OR ( TRUNC (ABS.FEC_DESDE) < TRUNC (SYSDATE) AND ( ABS.FEC_HASTA IS NULL OR TRUNC (ABS.FEC_HASTA) >= TRUNC (SYSDATE))))) <= 0";
    // Param 1 COD_CLIENTE
    private static final String SQL_EMAGINA_PROMO_TV_NADAL_21 = "SELECT COUNT (1) AS TOTAL FROM CC_ABONADOS A WHERE A.COD_CLIENTE = :1 AND A.FEC_INSTALACION <= SYSDATE AND A.COD_PAQUETE IN (170, 164, 55, 165) AND NOT EXISTS (SELECT * FROM CC_ABONADOS WHERE COD_CLIENTE = A.COD_CLIENTE AND FEC_INSTALACION <= SYSDATE AND COD_PAQUETE = 143) AND NOT EXISTS (SELECT * FROM CC_ABONADOS WHERE COD_CLIENTE = A.COD_CLIENTE AND COD_PAQUETE = 8020002)";

    // MAPPERS
    private static final ResultSetExtractor<AbonadosCCDTO> MAP_SINGLE_RESULT = (rs) -> {
        AbonadosCCDTO dto = null;
        if (rs.next()) {
            dto = new AbonadosCCDTO();

            dto.setId(rs.getLong("COD_ABONADO"));
            dto.setCodSec(rs.getLong("COD_SEC"));
            dto.setCliente(new ClienteCCDTO(rs.getLong("COD_CLIENTE")));
            dto.setTxtTerminal(StringUtils.trim(rs.getString("TXT_TERMINAL")));
            dto.setCodProvision(rs.getInt("COD_PROVISION"));
            dto.setPaquete(new PaquetesMKDTO(rs.getLong("COD_PAQUETE")));
            dto.getPaquete().setName(rs.getString("TXT_PAQUETE"));
            dto.setPlanTarifario(new PlanTarifRADTO(rs.getString("COD_PLANTARIF")));
            dto.getPlanTarifario().setName(rs.getString("DES_PLANTARIF"));
            dto.setDireccion(new DireccionCCDTO());
            dto.getDireccion().setTipoCalle(new TipoCalleCCDTO());
            dto.getDireccion().getTipoCalle().setName(rs.getString("TXT_TIPO_CALLE"));
            dto.getDireccion().setTxtCalle(rs.getString("TXT_CALLE"));
            dto.getDireccion().setCodPostal(rs.getString("COD_POSTAL"));
            dto.getDireccion().setLocalidad(new LocalidadGEDTO());
            dto.getDireccion().getLocalidad().setName(rs.getString("TXT_LOCALIDAD"));
            dto.getDireccion().getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
            dto.getDireccion().getLocalidad().getProvinciaGEDTO().setName(rs.getString("TXT_PROVINCIA"));
            dto.getDireccion().getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
            dto.getDireccion().getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setName(rs.getString("TXT_PAIS"));
        }
        return dto;
    };

    private static final RowMapper<AbonadosCCDTO> MAP_LIST_RESULT = (rs, index) -> {
        AbonadosCCDTO dto = new AbonadosCCDTO();

        dto.setId(rs.getLong("COD_ABONADO"));
        dto.setCodSec(rs.getLong("COD_SEC"));
        dto.setCliente(new ClienteCCDTO(rs.getLong("COD_CLIENTE")));
        dto.setTxtTerminal(StringUtils.trim(rs.getString("TXT_TERMINAL")));
        dto.setCodProvision(rs.getInt("COD_PROVISION"));
        dto.setPaquete(new PaquetesMKDTO(rs.getLong("COD_PAQUETE")));
        dto.getPaquete().setName(rs.getString("TXT_PAQUETE"));
        dto.setPlanTarifario(new PlanTarifRADTO(rs.getString("COD_PLANTARIF")));
        dto.getPlanTarifario().setName(rs.getString("DES_PLANTARIF"));
        dto.setDireccion(new DireccionCCDTO());
        dto.getDireccion().setTipoCalle(new TipoCalleCCDTO());
        dto.getDireccion().getTipoCalle().setName(rs.getString("TXT_TIPO_CALLE"));
        dto.getDireccion().setTxtCalle(rs.getString("TXT_CALLE"));
        dto.getDireccion().setCodPostal(rs.getString("COD_POSTAL"));
        dto.getDireccion().setLocalidad(new LocalidadGEDTO());
        dto.getDireccion().getLocalidad().setName(rs.getString("TXT_LOCALIDAD"));
        dto.getDireccion().getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
        dto.getDireccion().getLocalidad().getProvinciaGEDTO().setName(rs.getString("TXT_PROVINCIA"));
        dto.getDireccion().getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
        dto.getDireccion().getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setName(rs.getString("TXT_PAIS"));

        return dto;
    };

    private static final RowMapper<AbonadosCCDTO> MAP_LIST_RESULT_ABONADOS_CLIENTE_TXTTERMINAL_ORDER_FECBAJA = (rs, index) -> {
        AbonadosCCDTO dto = new AbonadosCCDTO();

        dto.setId(rs.getLong("COD_ABONADO"));

        return dto;
    };

    private static final RowMapper<AbonadosCCDTO> MAP_LIST_RESULT_ABONADOS_TELEFONIA = (rs, index) -> {
        AbonadosCCDTO dto = new AbonadosCCDTO();

        dto.setId(rs.getLong("COD_ABONADO"));
        dto.setTxtTerminal(StringUtils.trim(rs.getString("TXT_TERMINAL")));
        dto.setPlanTarifario(new PlanTarifRADTO());
        dto.getPlanTarifario().setName(rs.getString("DES_PLANTARIF"));
        dto.setFecBaja(rs.getDate("FEC_BAJA"));

        return dto;
    };

    private static final ResultSetExtractor<Integer> MAP_SINGLE_RESULT_TOTAL = (rs) -> {
        Integer count = 0;

        if (rs.next()) {
            count = rs.getInt("TOTAL");
        }

        return count;
    };

    @SuppressWarnings("deprecation")
    private static final RowMapper<AbonadosCCDTO> MAP_LIST_RESULT_ABONADOS_COD_SEC_VIGENTES = (rs, index) -> {
        AbonadosCCDTO dto = new AbonadosCCDTO();

        dto.setId(rs.getLong("COD_ABONADO"));
        dto.setCodSec(rs.getLong("COD_SEC"));
        dto.setPlanTarifario(new PlanTarifRADTO(rs.getString("COD_PLANTARIFARIO")));
        dto.setDescuentoTarifario(new PatDescuLlamMKRADTO());
        dto.getDescuentoTarifario().setId(rs.getLong("COD_DESCUENTOTARIFARIO"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public AbonadosCCDTO getById(AbonadosCCDTO dto) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);
        sql.append(SQLToken.AND);
        sql.append("AB.COD_ABONADO");
        sql.append(SQLToken.IGUAL);
        sql.append(dto.getId());

        return jdbcTemplate.query(sql.toString(), MAP_SINGLE_RESULT);
    }

    @Override
    public void save(AbonadosCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(AbonadosCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(AbonadosCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<AbonadosCCDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<AbonadosCCDTO> find(AbonadosCCDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);

        if (criteria.getCodProvision() != null) {
            sql.append(SQLToken.AND);
            sql.append("AB.COD_PROVISION");
            sql.append(SQLToken.IGUAL);
            sql.append(criteria.getCodProvision());
        }

        if (criteria.getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("AB.COD_ABONADO");
            sql.append(SQLToken.IGUAL);
            sql.append(criteria.getId());
        }

        if (criteria.getCliente() != null && criteria.getCliente().getId() != null) {
            sql.append(SQLToken.AND);
            sql.append("AB.COD_CLIENTE");
            sql.append(SQLToken.IGUAL);
            sql.append(criteria.getCliente().getId());
        }

        if (criteria.getVigente() != null) {
            sql.append(SQLToken.AND);
            sql.append("AB.FEC_BAJA");

            if (criteria.getVigente()) {
                sql.append(SQLToken.IS);
                sql.append(SQLToken.NULL);
            } else {
                sql.append(SQLToken.IS);
                sql.append(SQLToken.NOT);
                sql.append(SQLToken.NULL);
            }
        }

        if (criteria.getListCodPaquete() != null) {
            sql.append(SQLToken.AND);
            sql.append("AB.COD_PAQUETE").append(SQLToken.IN).append("(-1");

            for (Long codPaquete : criteria.getListCodPaquete()) {
                sql.append(",").append(codPaquete);
            }

            sql.append(")");
        }

        return jdbcTemplate.query(sql.toString(), MAP_LIST_RESULT);
    }

    public Integer emaginaPromoTvplusPlanFree(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_EMAGINA_PROMO_TVPLUS_PLAN_FREE, MAP_SINGLE_RESULT_TOTAL, dto.getCliente().getId());
    }

    public Integer emaginaPromoTvplusPlanFreeCondicionContratacion(AbonadosCCDTO dto) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL_EMAGINA_PROMO_TVPLUS_PLAN_FREE_CONDICION_CONTRATACION);

        sql.append(SQLToken.IN).append("(-1");

        for (Long codPaquete : dto.getListCodPaquete()) {
            sql.append(",").append(codPaquete);
        }

        sql.append(")");

        return jdbcTemplate.query(sql.toString(), MAP_SINGLE_RESULT_TOTAL, dto.getCliente().getId());
    }

    public List<AbonadosCCDTO> abonadosTelefonia(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_ABONADOS_TELEFONIA, MAP_LIST_RESULT_ABONADOS_TELEFONIA, dto.getCliente().getId());
    }

    public List<AbonadosCCDTO> abonadosClienteTxtTerminalOrderFecBaja(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_ABONADOS_CLIENTE_TXTTERMINAL_ORDER_FECBAJA, MAP_LIST_RESULT_ABONADOS_CLIENTE_TXTTERMINAL_ORDER_FECBAJA,
                dto.getCliente().getId(), dto.getTxtTerminal());
    }

    public List<AbonadosCCDTO> abonadosCodSecVigentes(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_ABONADOS_COD_SEC_VIGENTES, MAP_LIST_RESULT_ABONADOS_COD_SEC_VIGENTES, dto.getId());
    }

    public Integer abonadoActivoSinSuspensionFelix(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_ABONADO_ACTIVO_SIN_SUSPENSION_FELIX, MAP_SINGLE_RESULT_TOTAL, dto.getId(), dto.getCliente().getId());
    }

    public Integer emaginaPromoTvNadal21(AbonadosCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_EMAGINA_PROMO_TV_NADAL_21, MAP_SINGLE_RESULT_TOTAL, dto.getCliente().getId());
    }
}
