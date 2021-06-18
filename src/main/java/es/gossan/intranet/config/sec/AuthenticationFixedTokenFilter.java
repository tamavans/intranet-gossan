package es.gossan.intranet.config.sec;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import es.gossan.common.utils.Constantes;
import es.gossan.intranet.core.ConnectionProfile;
import es.gossan.intranet.sec.dto.GossanUser;

public class AuthenticationFixedTokenFilter extends OncePerRequestFilter {

    private final Log logger = LogFactory.getLog(this.getClass());

    public static final String INTERNAL_PATH_MATCHER = es.gossan.intranet.app.util.Constantes.API.INTERNAL + "/**";

    private AntPathRequestMatcher antMatcher = new AntPathRequestMatcher(INTERNAL_PATH_MATCHER);

    @Autowired
    private FixedTokenConfig fixedTokenConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authToken = request.getHeader(Constantes.Header.TOKEN_ID_INTRANET);

        logger.debug("Check URL: " + String.valueOf(request.getRequestURL()));
        if (authToken != null && authToken.equals(fixedTokenConfig.getToken()) && checkIp(request.getRemoteAddr())) {
            GossanUser user = new GossanUser();
            user.setConnectionProfile(new ConnectionProfile("securityDataSource"));
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        chain.doFilter(request, response);
    }

    private boolean checkIp(String ip) {
        return fixedTokenConfig.getListIpWhite().contains(ip);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !antMatcher.matches(request);
    }
}