package es.gossan.intranet.sec.service;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import es.gossan.intranet.app.util.Constantes;
import es.gossan.intranet.core.ConnectionProfile;
import es.gossan.intranet.core.exceptions.NotConnectionProfileException;

@Service
public class IdentifyProfileImpl implements IdentifyProfile {

    @Autowired
    @Lazy
    private SecurityProfileDetailService securityProfileDetailService;

    @Autowired
    @Lazy
    private HttpServletRequest request;

    @Override
    public ConnectionProfile acquire(String username) {
        Optional<ConnectionProfile> profile = getRequestConnection();
        if (!profile.isPresent()) {
            return getSecurityDatabaseConnection(username);
        }
        return profile.get();
    }

    private Optional<ConnectionProfile> getRequestConnection() {
        if (!StringUtils.isBlank(request.getServletPath()) && request.getServletPath().contains(Constantes.DATA_SOURCE_PRE_KEY_NAME)) {
            String profile = Constantes.DATA_SOURCE_PRE_KEY_NAME
                    + StringUtils.substringAfterLast(request.getServletPath(), Constantes.DATA_SOURCE_PRE_KEY_NAME);
            if (!StringUtils.isBlank(profile))
                return Optional.of(new ConnectionProfile(profile));
        }
        return Optional.empty();
    }

    private ConnectionProfile getSecurityDatabaseConnection(String username) {
        if (StringUtils.isBlank(username))
            throw new NotConnectionProfileException();
        return securityProfileDetailService.findProfileByUser(username);
    }
}
