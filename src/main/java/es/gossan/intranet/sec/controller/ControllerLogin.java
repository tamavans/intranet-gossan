package es.gossan.intranet.sec.controller;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.intranet.config.sec.JwtTokenUtil;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.sec.dto.AuthenticationRequest;
import es.gossan.intranet.sec.dto.AuthenticationResponse;
import es.gossan.intranet.sec.dto.GossanUser;
import es.gossan.intranet.sec.service.ConfigureNoAuthConnection;

@RestController
public class ControllerLogin {

    private static Logger LOGGER = LogManager.getLogger(ControllerLogin.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private ConfigureNoAuthConnection configureNoAuthConnection;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @RequestMapping(path = "/login/", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest) throws AuthenticationException {
        return createAuthenticationToken(authenticationRequest, null);
    }

    @RequestMapping(path = "/login/{jdbc}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest, @PathVariable String jdbc)
            throws AuthenticationException {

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

    @RequestMapping(path = "/login/", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> createAuthenticationToken(@RequestBody String body) throws AuthenticationException {
        return createAuthenticationToken(body, null);
    }

    @RequestMapping(path = "/login/{jdbc}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> createAuthenticationToken(@RequestBody String body, @PathVariable String jdbc) throws AuthenticationException {
        try {
            ObjectMapper mapper = null;
            AuthenticationRequest authenticationRequest = null;

            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            authenticationRequest = mapper.readValue(java.net.URLDecoder.decode(body, StandardCharsets.UTF_8.name()), AuthenticationRequest.class);

            return this.createAuthenticationToken(authenticationRequest, jdbc);
        } catch (JsonProcessingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (UnsupportedEncodingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
