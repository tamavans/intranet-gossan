package es.gossan.intranet.core;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import es.gossan.common.utils.Constantes;
import es.gossan.intranet.core.exceptions.NotConnectionProfileException;
import es.gossan.intranet.sec.dto.GossanUser;
import io.jsonwebtoken.Jwts;

public enum Context {
    app;

    public Map<String, Object> userInfo() {
        Map<String, Object> map = null;
        ServletRequestAttributes servlet = null;
        servlet = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes());

        if (servlet != null && servlet.getRequest() != null) {
            String token = servlet.getRequest().getHeader(Constantes.Header.AUTH);
            if (token != null && !token.trim().isEmpty()) {
                map = Jwts.parser().setSigningKey(Constantes.Securty.Jwt.SECURITY_KEY).parseClaimsJws(token).getBody();
            }
        }

        return map;
    }

    public String getRequestLocale() {
        Map<String, Object> map = userInfo();
        if (map != null) {
            return (String) map.get(Constantes.Securty.Jwt.CLAIM_KEY_LANG);
        }
        return "es";
    }

    /**
     * 
     * @return Devuelve el usuario autenticado. Si no existe devuelve null.
     */
    public GossanUser getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof GossanUser) {
            return (GossanUser) authentication.getPrincipal();
        }
        return null;
    }

    public ConnectionProfile getProfile() {
        GossanUser user = getUser();
        if (user != null && user.getConnectionProfile() != null && !StringUtils.isBlank(user.getConnectionProfile().getId())) {
            return user.getConnectionProfile();
        }
        throw new NotConnectionProfileException();
    }

    /**
     * Devuelve el objeto derivado del proceso de autenticación. Contiene todos los permisos del usuario.
     * 
     * @return objeto perfil de permisos del usuario.
     */
    public Authentication getUserAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
