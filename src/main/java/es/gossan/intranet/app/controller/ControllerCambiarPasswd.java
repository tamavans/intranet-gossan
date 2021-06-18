package es.gossan.intranet.app.controller;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.intranet.app.dto.CambiarPasswdRestDTO;
import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.app.service.ClienteCCService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerCambiarPasswd {

    private static Logger LOGGER = LogManager.getLogger(ControllerCambiarPasswd.class);

    @Autowired
    private ClienteCCService clienteCCService;

    @RequestMapping(value = "/cambiarPasswd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericResponseRestDTO cambiarPasswd(@RequestBody CambiarPasswdRestDTO cambiarPasswdRest) {
        try {
            GenericResponseRestDTO genericResponseRest = new GenericResponseRestDTO();
            ClienteCCDTO clienteCC;

            this.validaciones(cambiarPasswdRest);

            clienteCC = clienteCCService.findById(new ClienteCCDTO(Context.app.getUser().getCodCliente()));

            if (clienteCC.getTxtPasswordWeb().equals(cambiarPasswdRest.getPasswdOld())) {
                clienteCC.setTxtPasswordWeb(cambiarPasswdRest.getPasswd());

                clienteCCService.updateClienteRecuperarPasswd(clienteCC);

                genericResponseRest.setError(false);
            } else {
                genericResponseRest.setError(true);
                genericResponseRest
                        .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_CAMBIAR_PASSWD_BAD_PASSWD));
            }

            return genericResponseRest;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/cambiarPasswd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public GenericResponseRestDTO cambiarPasswd(@RequestBody String body) {
        try {
            ObjectMapper mapper = null;
            CambiarPasswdRestDTO cambiarPasswdRest = null;

            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            cambiarPasswdRest = mapper.readValue(java.net.URLDecoder.decode(body, StandardCharsets.UTF_8.name()), CambiarPasswdRestDTO.class);

            return this.cambiarPasswd(cambiarPasswdRest);
        } catch (JsonProcessingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (UnsupportedEncodingException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void validaciones(CambiarPasswdRestDTO cambiarPasswdRest) throws BusinessException {
        if (StringUtils.isBlank(cambiarPasswdRest.getPasswd()) || StringUtils.isBlank(cambiarPasswdRest.getPasswdOld())
                || StringUtils.length(cambiarPasswdRest.getPasswd()) > 200 || StringUtils.length(cambiarPasswdRest.getPasswdOld()) > 200) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos o contiene valores no válidos");
        }
    }
}
