package es.gossan.intranet.sec.service;

import java.util.Collection;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import es.gossan.intranet.core.ConnectionProfile;
import es.gossan.intranet.sec.dto.GossanUser;

@Service
public class ConfigureNoAuthConnectionImpl implements ConfigureNoAuthConnection {

    @Autowired
    private IdentifyProfile identifyProfile;

    @Override
    public void configure(String usernane) {
        final ConnectionProfile connectionProfile = identifyProfile.acquire(usernane);
        fakeAuth(connectionProfile);
    }

    private void fakeAuth(final ConnectionProfile connectionProfile) {
        SecurityContextHolder.getContext().setAuthentication(new Authentication() {

            /**
             * 
             */
            private static final long serialVersionUID = 6625015685677195893L;

            @Override
            public String getName() {
                return "no_auth";
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
            }

            @Override
            public boolean isAuthenticated() {
                return false;
            }

            @Override
            public Object getPrincipal() {
                return GossanUser.builder().accountNonExpired(false).accountNonLocked(false).authorities(Collections.emptyList())

                        .connectionProfile(connectionProfile)

                        .credentialsNonExpired(false).enabled(false).build();
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return null;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return Collections.emptyList();
            }
        });
    }

    @Override
    public void configure(ConnectionProfile connectionProfile) {
        Assert.notNull(connectionProfile, "ConnectionProfile is required");
        Assert.notNull(connectionProfile.getId(), "ConnectionProfile.id is required");
        fakeAuth(connectionProfile);
    }

}
