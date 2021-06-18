package es.gossan.intranet.sec.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import es.gossan.intranet.core.ConnectionProfile;

@Service
public class SecurityProfileDetailServiceImpl implements SecurityProfileDetailService {

    private static final String SQL_GET_PROFILE_BY_USER = "SELECT DATASOURCE FROM WEB_USERS WHERE USERNAME = :1";

    @Autowired
    private JdbcTemplate jdbcTemplateSecurity;

    @Override
    public ConnectionProfile findProfileByUser(String username) {
        assert username != null : "username is required";
        return new ConnectionProfile(jdbcTemplateSecurity.queryForObject(SQL_GET_PROFILE_BY_USER, new Object[] { username }, String.class));
    }
}
