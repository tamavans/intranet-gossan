package es.gossan.intranet.sec.service;

import es.gossan.intranet.core.ConnectionProfile;

public interface SecurityProfileDetailService {

    ConnectionProfile findProfileByUser(String username);
}
