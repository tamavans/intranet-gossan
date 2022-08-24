package es.gossan.intranet.app.controller;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.dto.RecuperarPasswdRestDTO;
import es.gossan.intranet.app.service.RecuperarPasswdService;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerRecuperarPasswd {

    private static Logger LOGGER = LogManager.getLogger(ControllerRecuperarPasswd.class);

    @Autowired
    private RecuperarPasswdService recuperarPasswdService;

    @RequestMapping(value = "/recuperarPasswd/", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericResponseRestDTO recuperarPasswd(@RequestBody RecuperarPasswdRestDTO recuperarPasswdRest) {
        return recuperarPasswd(recuperarPasswdRest, null);
    }

    @RequestMapping(value = "/recuperarPasswd/{jdbc}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericResponseRestDTO recuperarPasswd(@RequestBody RecuperarPasswdRestDTO recuperarPasswdRest, @PathVariable String jdbc) {
        try {
            GenericResponseRestDTO genericResponseRest = null;

            genericResponseRest = new GenericResponseRestDTO(false);

            recuperarPasswdService.ejecutar(recuperarPasswdRest, genericResponseRest);

            return genericResponseRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/recuperarPasswd/", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public GenericResponseRestDTO recuperarPasswd(@RequestBody String body) {
        return this.recuperarPasswd(body, null);
    }

    @RequestMapping(value = "/recuperarPasswd/{jdbc}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public GenericResponseRestDTO recuperarPasswd(@RequestBody String body, @PathVariable String jdbc) {
        try {
            ObjectMapper mapper = null;
            RecuperarPasswdRestDTO recuperarPasswdRest = null;

            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            recuperarPasswdRest = mapper.readValue(java.net.URLDecoder.decode(body, StandardCharsets.UTF_8.name()), RecuperarPasswdRestDTO.class);

            return this.recuperarPasswd(recuperarPasswdRest);
        } catch (JsonProcessingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (UnsupportedEncodingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/recuperarPasswdDNI/", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericResponseRestDTO recuperarPasswdDNI(@RequestBody RecuperarPasswdRestDTO recuperarPasswdRest) {
        return recuperarPasswdDNI(recuperarPasswdRest, null);
    }

    @RequestMapping(value = "/recuperarPasswdDNI/{jdbc}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericResponseRestDTO recuperarPasswdDNI(@RequestBody RecuperarPasswdRestDTO recuperarPasswdRest, @PathVariable String jdbc) {
        try {
            GenericResponseRestDTO genericResponseRest = null;

            genericResponseRest = new GenericResponseRestDTO(false);

            recuperarPasswdService.ejecutarByDni(recuperarPasswdRest, genericResponseRest);

            return genericResponseRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/recuperarPasswdDNI/", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public GenericResponseRestDTO recuperarPasswdDNI(@RequestBody String body) {
        return this.recuperarPasswdDNI(body, null);
    }

    @RequestMapping(value = "/recuperarPasswdDNI/{jdbc}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public GenericResponseRestDTO recuperarPasswdDNI(@RequestBody String body, @PathVariable String jdbc) {
        try {
            ObjectMapper mapper = null;
            RecuperarPasswdRestDTO recuperarPasswdRest = null;

            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            recuperarPasswdRest = mapper.readValue(java.net.URLDecoder.decode(body, StandardCharsets.UTF_8.name()), RecuperarPasswdRestDTO.class);

            return this.recuperarPasswdDNI(recuperarPasswdRest);
        } catch (JsonProcessingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (UnsupportedEncodingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
