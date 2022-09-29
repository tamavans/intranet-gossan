package es.gossan.intranet.app.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.intranet.core.BaseMapperInterface;

@Component("clienteCCDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ClienteCCMapper implements BaseMapperInterface<ClienteCCDTO> {

    // Param 1 COD_CLIENTE
    private static final String SQL = "SELECT C.IND_FORMAPAGO, C.IND_NUM_INTENTOS_WEB, C.TXT_PASSWORD_WEB, C.TXT_USUARIO_WEB, C.COD_CLIENTE, C.TXT_NOMBRE, C.TXT_APELLIDO, C.TXT_LAST_APELLIDO, C.TXT_INDFISCAL, C.TXT_NUMTELF1, C.TXT_NUMTELF2, C.TXT_EMAIL, C.TXT_NUMFORMATOPAGO, TC.TXT_TIPO_CALLE, D.TXT_CALLE, D.COD_POSTAL, L.TXT_LOCALIDAD, P.TXT_PROVINCIA, PA.TXT_PAIS FROM CC_CLIENTES C INNER JOIN CC_DIRECCION_CLIENTE DC ON DC.COD_CLIENTE = C.COD_CLIENTE INNER JOIN CC_DIRECCION D ON (DC.COD_DIRECCION = D.COD_DIRECCION AND D.COD_TIPO_DIRECCION = 2) INNER JOIN CC_TIPO_CALLE TC ON D.COD_TIPO_CALLE = TC.COD_TIPO_CALLE INNER JOIN GE_LOCALIDAD L ON D.COD_LOCALIDAD = L.COD_LOCALIDAD INNER JOIN GE_PROVINCIA P ON D.COD_PROVINCIA = P.COD_PROVINCIA INNER JOIN GE_PAIS PA ON PA.COD_PAIS = D.COD_PAIS WHERE C.COD_CLIENTE = :1 AND C.COD_SEC = ( SELECT MAX(S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE )";
    // Param 1 TXT_INDFISCAL
    // Param 2 TXT_NUMFORMATOPAGO
    private static final String SQL_CLIENTE_RECUPERAR_PASSWD = "SELECT COD_CLIENTE, TXT_EMAIL, TXT_PASSWORD_WEB, TXT_USUARIO_WEB, TXT_NUMTELF1, IND_NUM_INTENTOS_WEB FROM CC_CLIENTES C INNER JOIN CO_FORMAPAGO P ON C.IND_FORMAPAGO = P.COD_FORMAPAGO WHERE C.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE) AND UPPER (C.TXT_INDFISCAL) LIKE :1 AND ( P.COD_N19 IS NULL OR P.COD_N19 = 0 OR SUBSTR (TXT_NUMFORMATOPAGO, LENGTH (TXT_NUMFORMATOPAGO) - 3) LIKE :2)";
    // Param 1 TXT_USUARIO_WEB
    private static final String SQL_CLIENTE_RECUPERAR_PASSWD_DNI = "SELECT COD_CLIENTE, TXT_EMAIL, TXT_PASSWORD_WEB, TXT_USUARIO_WEB, TXT_NUMTELF1, IND_NUM_INTENTOS_WEB FROM CC_CLIENTES C INNER JOIN CO_FORMAPAGO P ON C.IND_FORMAPAGO = P.COD_FORMAPAGO WHERE C.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE) AND UPPER (C.TXT_USUARIO_WEB) LIKE :1";
    // Param 1 TXT_USUARIO_WEB
    // Param 2 TXT_PASSWORD_WEB
    // Param 3 TXT_EMAIL
    // Param 4 TXT_NUMTELF1
    // Param 5 CODCLIENTE
    private static final String SQL_UPDATE_CLIENTE_RECUPERAR_PASSWD = "UPDATE CC_CLIENTES C SET C.TXT_USUARIO_WEB = :USU, C.TXT_PASSWORD_WEB = :PASS, C.TXT_EMAIL = :MAIL, C.TXT_NUMTELF1 = :TELF, C.IND_NUM_INTENTOS_WEB = :NUMINTENTOS WHERE C.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE) AND C.COD_CLIENTE = :CODCLIENTE";

    // MAPPERS
    private static final ResultSetExtractor<ClienteCCDTO> MAP_SINGLE_RESULT = (rs) -> {
        ClienteCCDTO dto = null;
        if (rs.next()) {
            DireccionCCDTO direccion = null;
            DireccionClienteCCDTO direccionCliente = null;

            dto = new ClienteCCDTO();

            dto.setFormapago(new FormaPagoCODTO(rs.getLong("IND_FORMAPAGO")));
            dto.setIndNumIntentosWeb(rs.getInt("IND_NUM_INTENTOS_WEB"));
            dto.setTxtPasswordWeb(rs.getString("TXT_PASSWORD_WEB"));
            dto.setTxtUsuarioWeb(rs.getString("TXT_USUARIO_WEB"));
            dto.setId(rs.getLong("COD_CLIENTE"));
            dto.setTxtNombre(rs.getString("TXT_NOMBRE"));
            dto.setTxtApellido(rs.getString("TXT_APELLIDO"));
            dto.setTxtLastApellido(rs.getString("TXT_LAST_APELLIDO"));
            dto.setTxtIndfiscal(rs.getString("TXT_INDFISCAL"));
            dto.setTxtNumtelf1(rs.getString("TXT_NUMTELF1"));
            dto.setTxtNumtelf2(rs.getString("TXT_NUMTELF2"));
            dto.setTxtEmail(rs.getString("TXT_EMAIL"));
            dto.setTxtNumformatopago(rs.getString("TXT_NUMFORMATOPAGO"));

            dto.setDirecciones(new ArrayList<>());

            direccion = new DireccionCCDTO();
            direccion.setTipoCalle(new TipoCalleCCDTO());
            direccion.getTipoCalle().setName(rs.getString("TXT_TIPO_CALLE"));
            direccion.setTxtCalle(rs.getString("TXT_CALLE"));
            direccion.setCodPostal(rs.getString("COD_POSTAL"));
            direccion.setLocalidad(new LocalidadGEDTO());
            direccion.getLocalidad().setName(rs.getString("TXT_LOCALIDAD"));
            direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
            direccion.getLocalidad().getProvinciaGEDTO().setName(rs.getString("TXT_PROVINCIA"));
            direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
            direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setName(rs.getString("TXT_PAIS"));
            direccion.setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor()));

            direccionCliente = new DireccionClienteCCDTO();
            direccionCliente.setDireccion(direccion);

            dto.getDirecciones().add(direccionCliente);
        }
        return dto;
    };

    private static final RowMapper<ClienteCCDTO> MAP_LIST_RESULT_RECUPERAR_PASSWD = (rs, index) -> {
        ClienteCCDTO dto = new ClienteCCDTO();

        dto.setId(rs.getLong("COD_CLIENTE"));
        dto.setTxtEmail(rs.getString("TXT_EMAIL"));
        dto.setTxtUsuarioWeb(rs.getString("TXT_USUARIO_WEB"));
        dto.setTxtPasswordWeb(rs.getString("TXT_PASSWORD_WEB"));
        dto.setTxtNumtelf1(rs.getString("TXT_NUMTELF1"));
        dto.setIndNumIntentosWeb(rs.getInt("IND_NUM_INTENTOS_WEB"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public ClienteCCDTO getById(ClienteCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL, MAP_SINGLE_RESULT, dto.getId());
    }

    @Override
    public void save(ClienteCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(ClienteCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public void delete(ClienteCCDTO dto) throws DataAccessException {
        // TODO Auto-generated method stub

    }

    @Override
    public List<ClienteCCDTO> getAll() throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<ClienteCCDTO> find(ClienteCCDTO criteria) throws DataAccessException {
        // TODO Auto-generated method stub
        return null;
    }

    public List<ClienteCCDTO> clienteRecuperarPasswd(ClienteCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_CLIENTE_RECUPERAR_PASSWD, MAP_LIST_RESULT_RECUPERAR_PASSWD, dto.getTxtIndfiscal(), dto.getTxtNumformatopago());
    }

    public List<ClienteCCDTO> clienteRecuperarPasswdDNI(ClienteCCDTO dto) throws DataAccessException {
        return jdbcTemplate.query(SQL_CLIENTE_RECUPERAR_PASSWD_DNI, MAP_LIST_RESULT_RECUPERAR_PASSWD, dto.getTxtUsuarioWeb());
    }

    public void updateClienteRecuperarPasswd(ClienteCCDTO dto) throws DataAccessException {
        jdbcTemplate.update(SQL_UPDATE_CLIENTE_RECUPERAR_PASSWD, dto.getTxtUsuarioWeb(), dto.getTxtPasswordWeb(), dto.getTxtEmail(),
                dto.getTxtNumtelf1(), dto.getIndNumIntentosWeb(), dto.getId());
    }
}
