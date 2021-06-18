package es.gossan.intranet.sec.listener;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import es.gossan.intranet.sec.service.UserIntentService;

@Component
public class AuthenticationFailureListener implements ApplicationListener<AuthenticationFailureBadCredentialsEvent> {

    private static Logger LOGGER = LogManager.getLogger(AuthenticationFailureListener.class);

    @Autowired
    @Lazy
    private HttpServletRequest request;

    @Autowired
    @Lazy
    private UserIntentService userIntentService;

    public void onApplicationEvent(AuthenticationFailureBadCredentialsEvent e) {
        String username = null;
        if (e.getAuthentication().getPrincipal() instanceof UserDetails)
            username = ((UserDetails) e.getAuthentication().getPrincipal()).getUsername();
        else if (e.getAuthentication().getPrincipal() instanceof String)
            username = (String) e.getAuthentication().getPrincipal();
        if (!StringUtils.isBlank(username))
            userIntentService.updateIntent(username);
        LOGGER.info(String.format("[login] %s failed [IP] %s", String.valueOf(username), String.valueOf(request.getRemoteAddr())));
        LOGGER.info(request.getRemoteHost());
    }

}
