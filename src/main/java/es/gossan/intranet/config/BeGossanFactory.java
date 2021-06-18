package es.gossan.intranet.config;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.validator.internal.util.ConcurrentReferenceHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestTemplate;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.ConnectionProfile;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.it.connector.TokenBeGossanConnector;

@Configuration
public class BeGossanFactory {

    private static final Logger LOGGER = LogManager.getLogger(BeGossanFactory.class);
    @Autowired
    @Lazy
    private ParamGSService paramGSService;

    @Autowired
    @Lazy
    private RestTemplate restTemplate;

    private Map<String, TokenBeGossanConnector> mapConnector = new ConcurrentReferenceHashMap<>();

    @Bean(name = "tokenBeGossanService")
    @Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
    public TokenBeGossanConnector getTokenManagerBeGossan() {
        ConnectionProfile profile = Context.app.getProfile();
        mapConnector.computeIfAbsent(profile.getId(), k -> create());
        return mapConnector.get(profile.getId());
    }

    private TokenBeGossanConnector create() {
        TokenBeGossanConnector.TokenBeGossanConnectorBuilder tokenBeGossanBuilder = TokenBeGossanConnector.builder();
        try {
            ParamGSDTO param = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_BE_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tokenBeGossanBuilder.url(param.getValor());
            } else {
                param = paramGSService.obtenerParametro(FinalParamGSEnum.BE_URL);
                if (param != null && !StringUtils.isBlank(param.getValor()))
                    tokenBeGossanBuilder.url(param.getValor());
            }

            param = paramGSService.obtenerParametro(FinalParamGSEnum.BE_USR);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                tokenBeGossanBuilder.user(param.getValor());

            param = paramGSService.obtenerParametro(FinalParamGSEnum.BE_PWD);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                tokenBeGossanBuilder.passwd(param.getValor());
            param = null;
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
        return tokenBeGossanBuilder.restTemplate(restTemplate).build();
    }
}
