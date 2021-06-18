package es.gossan.intranet.sec.controller;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.intranet.app.util.Constantes;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.sec.service.UserIntranetService;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(Constantes.API.INTERNAL)
public class ControllerUserIntranet {

    private static Logger LOGGER = LogManager.getLogger(ControllerUserIntranet.class);

    @Autowired
    UserIntranetService userIntranetService;

    @RequestMapping(path = "/user/{username}", method = RequestMethod.GET)
    public UserIntranetDTO obtenerPorUsername(@PathVariable String username) {
        try {
            List<UserIntranetDTO> listUserIntranet;

            listUserIntranet = userIntranetService.find(new UserIntranetDTO(username));

            if (!listUserIntranet.isEmpty()) {
                return listUserIntranet.get(0);
            }

            return null;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/user", method = RequestMethod.POST)
    public void create(@RequestBody UserIntranetDTO userIntranet) {
        try {
            userIntranetService.create(userIntranet);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/user/{username}", method = RequestMethod.DELETE)
    public void eliminarPorUsername(@PathVariable String username) {
        try {
            userIntranetService.delete(new UserIntranetDTO(username));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/user/{username}", method = RequestMethod.PUT)
    public void modify(@PathVariable String username, @RequestBody UserIntranetDTO userIntranet) {
        try {
            userIntranetService.modify(username, userIntranet);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            LOGGER.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
