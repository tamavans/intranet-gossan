package es.gossan.intranet.sec.service;

import es.gossan.intranet.core.ConnectionProfile;

public interface ConfigureNoAuthConnection {

    void configure(String usernane);

    void configure(ConnectionProfile connectionProfile);
}
