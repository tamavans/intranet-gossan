package es.gossan.intranet.sec.service;

import es.gossan.intranet.core.ConnectionProfile;

public interface IdentifyProfile {

    ConnectionProfile acquire(String username);
}
