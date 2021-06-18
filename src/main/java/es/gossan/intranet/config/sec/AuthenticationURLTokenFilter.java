package es.gossan.intranet.config.sec;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import es.gossan.intranet.sec.dto.GossanUser;

public class AuthenticationURLTokenFilter extends OncePerRequestFilter {

    private final Log logger = LogFactory.getLog(this.getClass());

    public static final String DOWNLOAD_PATH_MATCHER = "/descarga*/**";

    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    private AntPathRequestMatcher antMatcher = new AntPathRequestMatcher(DOWNLOAD_PATH_MATCHER);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authToken = recoveryURIToken(request.getRequestURI());

        logger.debug("Check URL: " + String.valueOf(request.getRequestURL()));

        if (!StringUtils.isBlank(authToken)) {

            String username = jwtTokenUtil.getUsernameFromToken(authToken);
            logger.debug("Check User: " + String.valueOf(username));

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                if (jwtTokenUtil.validateToken(authToken)) {

                    GossanUser user = jwtTokenUtil.getGossanUser(authToken);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    logger.debug("Authenticated user " + username + ", setting security context");
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        chain.doFilter(request, response);
    }

    private String recoveryURIToken(String uri) {
        String[] path = StringUtils.split(uri, "/");

        if (path != null && path.length > 0) {
            if (path.length > 2)
                return path[2];
            else
                return path[path.length - 1];
        }
        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !antMatcher.matches(request);
    }
}