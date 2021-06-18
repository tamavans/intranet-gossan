package es.gossan.intranet.sec.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import es.gossan.intranet.sec.dto.GossanUser;
import es.gossan.intranet.sec.service.UserIntentService;

@Component
public class AuthenticationSuccessEventListener implements ApplicationListener<AuthenticationSuccessEvent> {

    @Autowired
    @Lazy
    private UserIntentService userIntentService;

    public void onApplicationEvent(AuthenticationSuccessEvent e) {
        GossanUser gossanUser = (GossanUser) e.getAuthentication().getPrincipal();
        userIntentService.initIntent(gossanUser.getCodCliente());
    }

}
