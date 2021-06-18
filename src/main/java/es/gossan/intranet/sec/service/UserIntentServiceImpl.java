package es.gossan.intranet.sec.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import es.gossan.intranet.app.util.Constantes;

@Service
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class UserIntentServiceImpl implements UserIntentService {

    private static final String SQL_INICIALIZAR_INTENTOS = " UPDATE CC_CLIENTES C  "

            + " SET IND_NUM_INTENTOS_WEB = 0 "

            + " WHERE C.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE)"

            + "    AND C.COD_CLIENTE = :1 ";

    private static final String SQL_ACTUALIZAR_INTENTOS = " UPDATE CC_CLIENTES C  "

            + " SET IND_NUM_INTENTOS_WEB = IND_NUM_INTENTOS_WEB +1 "

            + " WHERE C.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE)"

            + "    AND C.TXT_USUARIO_WEB LIKE :1 AND IND_NUM_INTENTOS_WEB <= " + Constantes.MAX_INTENTOS;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public int updateIntent(String username) {
        return jdbcTemplate.update(SQL_ACTUALIZAR_INTENTOS, new Object[] { username });
    }

    @Override
    public int initIntent(long codCliente) {
        return jdbcTemplate.update(SQL_INICIALIZAR_INTENTOS, new Object[] { codCliente });
    }
}
