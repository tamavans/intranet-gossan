package es.gossan.intranet.sec.controller;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.intranet.config.sec.JwtTokenUtil;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.sec.dto.AuthenticationRequest;
import es.gossan.intranet.sec.dto.AuthenticationResponse;
import es.gossan.intranet.sec.dto.GossanUser;
import es.gossan.intranet.sec.service.ConfigureNoAuthConnection;

@RestController
public class ControllerLogin {

    private static final Logger LOGGER = LogManager.getLogger(ControllerLogin.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private ConfigureNoAuthConnection configureNoAuthConnection;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostMapping(path = "/login/", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthenticationResponse> createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest)
            throws AuthenticationException {
        return createAuthenticationToken(authenticationRequest, null);
    }

    @PostMapping(path = "/login/{jdbc}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthenticationResponse> createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest,
            @PathVariable String jdbc) throws AuthenticationException {
        try {
            return authentication(authenticationRequest);
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/login/", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<AuthenticationResponse> createAuthenticationToken(@RequestParam("user") String user,
            @RequestParam("passwd") String password, @RequestParam("lang") String lang) throws AuthenticationException {
        return createAuthenticationToken(user, password, lang, null);
    }

    @PostMapping(path = "/login/{jdbc}", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<AuthenticationResponse> createAuthenticationToken(@RequestParam("user") String user,
            @RequestParam("passwd") String password, @RequestParam("lang") String lang, @PathVariable String jdbc) throws AuthenticationException {
        try {
            AuthenticationRequest authenticationRequest = new AuthenticationRequest();

            authenticationRequest.setUser(user);
            authenticationRequest.setPasswd(password);
            authenticationRequest.setLang(lang);

            return authentication(authenticationRequest);
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    private ResponseEntity<AuthenticationResponse> authentication(AuthenticationRequest authenticationRequest) throws AuthenticationException {
        if (StringUtils.isBlank(authenticationRequest.getUser()) || StringUtils.isBlank(authenticationRequest.getPasswd())) {
            throw new UsernameNotFoundException("Username and passwd must be provided");
        }

        // sett config default
        configureNoAuthConnection.configure(authenticationRequest.getUser());

        // Perform the security
        final Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(authenticationRequest.getUser(), authenticationRequest.getPasswd()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Reload password post-security so we can generate token
        final UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        ((GossanUser) authentication.getPrincipal()).setLang(authenticationRequest.getLang());
        final String token = jwtTokenUtil.generateToken(userDetails);

        // Return the token
        return ResponseEntity.ok(new AuthenticationResponse(token, ((GossanUser) authentication.getPrincipal()).getTelefono()));
    }
}
