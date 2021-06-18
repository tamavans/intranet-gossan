package es.gossan.intranet;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import es.gossan.intranet.core.ConnectionProfile;
import es.gossan.intranet.sec.dto.GossanUser;

public class BasicIntranetTest {

    @BeforeAll
    public static void setup() {
        System.setProperty("GOSSAN_HOME", "file:/Users/gossan/app/resources/");
    }

    @BeforeEach
    public void setupUser() {
        GossanUser user = GossanUser.builder().accountNonExpired(true).accountNonLocked(true).credentialsNonExpired(true).username("test")

                .password("test")

                .enabled(true)

                .connectionProfile(new ConnectionProfile("jdbc.1"))

                .authorities(AuthorityUtils.NO_AUTHORITIES).build();
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

}
