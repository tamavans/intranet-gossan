package es.gossan.intranet.sec.service;

import java.io.Serializable;
import java.sql.Types;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.BeanIds;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import es.gossan.intranet.app.util.Constantes;
import es.gossan.intranet.sec.dto.GossanUser;

@Service(BeanIds.USER_DETAILS_SERVICE)
public class GossanUserDetailsService implements UserDetailsService, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 190429285586340949L;

    private static final String SQL_LOGIN = "SELECT COD_CLIENTE "

            + ", TXT_PASSWORD_WEB"

            + " , (select count(1) from cc_abonados a "

            + "        where  a.cod_sec = (select MAX(b.cod_sec) from cc_abonados b where b.cod_abonado = a.cod_abonado) "
            + "                and (a.txt_terminal like '6%' or a.txt_terminal like '7%'  or a.txt_terminal like '8%' or a.txt_terminal like '9%' ) and cod_cliente = c.cod_cliente "
            + "    ) AS TLF "

            + " , IND_NUM_INTENTOS_WEB "

            + " FROM CC_CLIENTES C "

            + " WHERE C.COD_SEC = (SELECT MAX (S.COD_SEC) FROM CC_CLIENTES S WHERE S.COD_CLIENTE = C.COD_CLIENTE)"

            + "    AND TXT_USUARIO_WEB LIKE :1 "

            + "    AND FEC_HASTA IS NULL ";

    @Autowired
    @Lazy
    private IdentifyProfile identifyProfile;

    @Autowired
    @Lazy
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        GossanUser user = jdbcTemplate.query(SQL_LOGIN, new String[] { username }, new int[] { Types.VARCHAR }, resultSet -> {
            if (resultSet.next()) {

                return GossanUser.builder()

                        .accountNonExpired(true)

                        .accountNonLocked(true)

                        .enabled(Constantes.MAX_INTENTOS > resultSet.getInt("IND_NUM_INTENTOS_WEB"))

                        .credentialsNonExpired(true)

                        .codCliente(resultSet.getLong("COD_CLIENTE"))

                        .telefono(resultSet.getInt("TLF") > 0)

                        .username(username)

                        .connectionProfile(identifyProfile.acquire(username))

                        .password(passwordEncoder.encode(resultSet.getString("TXT_PASSWORD_WEB")))

                        .authorities(AuthorityUtils.NO_AUTHORITIES)

                        .build();
            }
            return null;
        });

        if (user == null)
            throw new UsernameNotFoundException(String.format("User %s has no GrantedAuthority", username));

        return user;

    }

}
