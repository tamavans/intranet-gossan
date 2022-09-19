package es.gossan.intranet.app.service;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.intranet.app.dto.GenericResponseRestDTO;
import es.gossan.intranet.app.dto.RecuperarPasswdRestDTO;
import es.gossan.intranet.app.lang.FinalMessageKey;
import es.gossan.intranet.app.lang.UtilsMessageEnum;
import es.gossan.intranet.app.util.Constantes;
import es.gossan.intranet.core.ConnectionProfile;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessErrorCode;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.it.gosbilling.GosbillingConnector;
import es.gossan.intranet.sec.service.ConfigureNoAuthConnection;
import es.gossan.intranet.sec.service.UserIntranetService;

@Component("recuperarPasswdService")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class RecuperarPasswdService implements Serializable {

    private static Logger LOGGER = LogManager.getLogger(RecuperarPasswdService.class);

    /**
     * 
     */
    private static final long serialVersionUID = 3540275524622352061L;

    @Autowired
    private Map<String, DataSource> datasourcesMap;

    @Autowired
    @Lazy
    private ParamGSService paramGSService;

    @Autowired
    @Lazy
    private ClienteCCService clienteCCService;

    @Autowired
    @Lazy
    private FacturaBIService facturaBIService;

    @Autowired
    @Lazy
    private GosbillingConnector gosbillingConnector;

    @Autowired
    @Lazy
    private HttpServletRequest request;

    @Autowired
    private ConfigureNoAuthConnection configureNoAuthConnection;

    @Autowired
    private UserIntranetService userIntranetService;

    public void ejecutar(RecuperarPasswdRestDTO recuperarPasswdRest, GenericResponseRestDTO genericResponseRest)
            throws BusinessException, RuleException {
        ClienteCCDTO clienteCCTemp = null;
        List<ClienteCCDTO> listClienteCC = null;
        ConnectionProfile connectionProfile = null;
        ClienteCCDTO clienteCC = null;
        StringBuilder log = null;

        log = new StringBuilder();
        LOGGER.info(log.append("[ACLIENTE] Recuperar pass. IP: ").append(StringUtils.trim(request.getRemoteAddr())));

        // Validaciones iniciales no dependiente de la BD
        if (this.validaciones(recuperarPasswdRest, genericResponseRest)) {

            // Recorro todos los datasoruces configurados y busco al cliente candidato, si hay más de un posible candidato no hacemos nada
            for (String keyLoop : datasourcesMap.keySet()) {

                if (keyLoop.contains(Constantes.DATA_SOURCE_PRE_KEY_NAME)) {
                    // Establezco la conexión en la que vamos a buscar al cliente
                    configureNoAuthConnection.configure(new ConnectionProfile(keyLoop));

                    // Busco al cliente
                    clienteCCTemp = new ClienteCCDTO();

                    clienteCCTemp.setTxtIndfiscal(recuperarPasswdRest.getDni().toUpperCase());
                    clienteCCTemp.setTxtNumformatopago(recuperarPasswdRest.getCcc());

                    listClienteCC = clienteCCService.clienteRecuperarPasswd(clienteCCTemp);

                    // Si sólo localizo a un cliente
                    if (listClienteCC.size() == 1) {
                        clienteCCTemp = listClienteCC.get(0);

                        // Seguimos si no ha superado el numero de acceso fallidos
                        if (clienteCCTemp.getIndNumIntentosWeb() <= Constantes.MAX_INTENTOS) {

                            // Valido el importe y número de la factura segun proceda
                            if (validarImpFacturaNumFactura(recuperarPasswdRest, genericResponseRest, clienteCCTemp)) {
                                if (connectionProfile == null) {
                                    clienteCC = clienteCCTemp;
                                    connectionProfile = new ConnectionProfile(keyLoop);
                                } else {
                                    log = new StringBuilder();
                                    LOGGER.info(log.append("[ACLIENTE] Recuperar pass. Se ha encontrado el mismo usuario en dos conexiones ")
                                            .append(connectionProfile.getId()).append(" y ").append(keyLoop).toString());
                                    clienteCC = null;
                                    connectionProfile = null;
                                    break;
                                }
                            }
                        }
                    } else if (listClienteCC.size() > 2) {
                        log = new StringBuilder();
                        LOGGER.info(log.append("[ACLIENTE] Recuperar pass. Encontrado más de un cliente en la conexión ").append(keyLoop).toString());
                        clienteCC = null;
                        connectionProfile = null;
                        break;
                    }
                }
            }

            if (!genericResponseRest.isError()) {
                if (connectionProfile != null && clienteCC != null) {
                    log = new StringBuilder();
                    LOGGER.info(log.append("[ACLIENTE] Recuperar pass. Encontrada conexión ").append(connectionProfile.getId()).toString());

                    // Establezco la conexión del cliente
                    configureNoAuthConnection.configure(connectionProfile);

                    // Actualizo los datos del cliente para establecer los datos de acceso
                    this.updateCliente(recuperarPasswdRest, clienteCC, connectionProfile);

                    if (gosbillingConnector.recPass(clienteCC)) {
                        LOGGER.info("[ACLIENTE] Recuperar pass: correo enviado");
                        genericResponseRest.setError(false);
                    } else {
                        LOGGER.error("[ACLIENTE] Recuperar pass: Error al enviar el mail");
                        genericResponseRest.setError(true);
                        genericResponseRest.addMsg(
                                UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_GEN));
                    }
                } else {
                    genericResponseRest.setError(true);
                    genericResponseRest
                            .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_GEN));
                }
            }
        }

    }

    public void ejecutarByDni(RecuperarPasswdRestDTO recuperarPasswdRest, GenericResponseRestDTO genericResponseRest)
            throws BusinessException, RuleException {
        ClienteCCDTO clienteCCTemp = null;
        List<ClienteCCDTO> listClienteCC = null;
        ConnectionProfile connectionProfile = null;
        ClienteCCDTO clienteCC = null;
        StringBuilder log = null;

        log = new StringBuilder();
        LOGGER.info(log.append("[ACLIENTE] Recuperar pass. IP: ").append(StringUtils.trim(request.getRemoteAddr())));

        // Validaciones iniciales no dependiente de la BD
        if (this.validacionDNI(recuperarPasswdRest, genericResponseRest)) {

            // Recorro todos los datasoruces configurados y busco al cliente candidato, si hay más de un posible candidato no hacemos nada
            for (String keyLoop : datasourcesMap.keySet()) {

                if (keyLoop.contains(Constantes.DATA_SOURCE_PRE_KEY_NAME)) {
                    // Establezco la conexión en la que vamos a buscar al cliente
                    configureNoAuthConnection.configure(new ConnectionProfile(keyLoop));

                    // Busco al cliente
                    clienteCCTemp = new ClienteCCDTO();

                    clienteCCTemp.setTxtUsuarioWeb(recuperarPasswdRest.getDni().toUpperCase());

                    listClienteCC = clienteCCService.clienteRecuperarPasswdDNI(clienteCCTemp);

                    // Si sólo localizo a un cliente
                    if (listClienteCC.size() == 1) {
                        clienteCCTemp = listClienteCC.get(0);

                        // Seguimos si no ha superado el numero de acceso fallidos
                        if (clienteCCTemp.getTxtEmail() != null && !clienteCCTemp.getTxtEmail().isEmpty()
                                && clienteCCTemp.getIndNumIntentosWeb() <= Constantes.MAX_INTENTOS) {

                            if (connectionProfile == null) {
                                clienteCC = clienteCCTemp;
                                recuperarPasswdRest.setMail(clienteCC.getTxtEmail());
                                connectionProfile = new ConnectionProfile(keyLoop);
                            } else {
                                log = new StringBuilder();
                                LOGGER.info(log.append("[ACLIENTE] Recuperar pass. Se ha encontrado el mismo usuario en dos conexiones ")
                                        .append(connectionProfile.getId()).append(" y ").append(keyLoop).toString());
                                clienteCC = null;
                                connectionProfile = null;
                                break;
                            }

                        }
                    } else if (listClienteCC.size() > 2) {
                        log = new StringBuilder();
                        LOGGER.info(log.append("[ACLIENTE] Recuperar pass. Encontrado más de un cliente en la conexión ").append(keyLoop).toString());
                        clienteCC = null;
                        connectionProfile = null;
                        break;
                    }
                }
            }

            if (!genericResponseRest.isError()) {
                if (connectionProfile != null && clienteCC != null) {
                    log = new StringBuilder();
                    LOGGER.info(log.append("[ACLIENTE] Recuperar pass. Encontrada conexión ").append(connectionProfile.getId()).toString());

                    // Establezco la conexión del cliente
                    configureNoAuthConnection.configure(connectionProfile);

                    // Actualizo los datos del cliente para establecer los datos de acceso
                    this.updateCliente(recuperarPasswdRest, clienteCC, connectionProfile);

                    if (gosbillingConnector.recPass(clienteCC)) {
                        LOGGER.info("[ACLIENTE] Recuperar pass: correo enviado");
                        genericResponseRest.setError(false);
                        genericResponseRest.addMsg(clienteCC.getTxtEmail());
                    } else {
                        LOGGER.error("[ACLIENTE] Recuperar pass: Error al enviar el mail");
                        genericResponseRest.setError(true);
                        genericResponseRest.addMsg(
                                UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_GEN));
                    }
                } else {
                    genericResponseRest.setError(true);
                    genericResponseRest
                            .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_GEN));
                }
            }
        }

    }

    private boolean validaciones(RecuperarPasswdRestDTO recuperarPasswdRest, GenericResponseRestDTO genericResponseRest)
            throws BusinessException, RuleException {
        boolean valido = true;

        if (StringUtils.isBlank(recuperarPasswdRest.getMail()) || StringUtils.length(recuperarPasswdRest.getMail()) > 200
                || StringUtils.isBlank(recuperarPasswdRest.getDni()) || StringUtils.length(recuperarPasswdRest.getDni()) > 50
                || StringUtils.length(recuperarPasswdRest.getDni()) <= 7
                || (StringUtils.isNotBlank(recuperarPasswdRest.getCcc()) && StringUtils.length(recuperarPasswdRest.getCcc()) != 4)
                || (StringUtils.isNotBlank(recuperarPasswdRest.getNumFactura()) && StringUtils.length(recuperarPasswdRest.getNumFactura()) > 20)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos o contiene valores no válidos");
        } else {
            if (!EmailValidator.instance.validarMail(recuperarPasswdRest.getMail())) {
                valido = false;
                genericResponseRest.setError(true);
                genericResponseRest
                        .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_MAIL));
            }
        }
        return valido;
    }

    private boolean validacionDNI(RecuperarPasswdRestDTO recuperarPasswdRest, GenericResponseRestDTO genericResponseRest)
            throws BusinessException, RuleException {
        boolean valido = true;

        if (StringUtils.isBlank(recuperarPasswdRest.getDni()) || StringUtils.length(recuperarPasswdRest.getDni()) > 50
                || StringUtils.length(recuperarPasswdRest.getDni()) <= 7) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos o contiene valores no válidos");
        }

        return valido;
    }

    private boolean validarImpFacturaNumFactura(RecuperarPasswdRestDTO recuperarPasswdRest, GenericResponseRestDTO genericResponseRest,
            ClienteCCDTO clienteCC) throws BusinessException {
        boolean valido = true;
        ParamGSDTO paramGS = null;
        FacturaBIDTO facturaBI = null;
        Boolean validarImporte = false;
        Boolean validarNumFactura = false;

        // Obtengo los valores del modo de validación
        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_RECOVER_IMP_FACTURA);
        validarImporte = (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && paramGS.getValor().equals("1"));

        paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_RECOVER_NUM_FACTURA);
        validarNumFactura = (paramGS != null && !StringUtils.isBlank(paramGS.getValor()) && paramGS.getValor().equals("1"));

        // Si no se ha definidio los parametros por defecto validamos el importe
        if (validarImporte == false && validarNumFactura == false) {
            validarImporte = true;
        }

        // Valido que tenemos el importe si este es el método de validación
        if (validarImporte && recuperarPasswdRest.getImporte() == null) {
            valido = false;
            genericResponseRest.setError(true);
            genericResponseRest
                    .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_IMPFACTURA));
        }

        // Valido que tenemos el número de la factura si este es el método de validación
        if (validarNumFactura && StringUtils.isBlank(recuperarPasswdRest.getNumFactura())) {
            valido = false;
            genericResponseRest.setError(true);
            genericResponseRest
                    .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_NUMFACTURA));
        }

        // Si en este punto es válido, tenemos la información suficiente para validar contra la BD
        if (valido) {
            facturaBI = new FacturaBIDTO();
            facturaBI.setClienteDTO(clienteCC);

            facturaBI = facturaBIService.ultimaFacturaCargo(facturaBI);

            if (validarImporte && recuperarPasswdRest.getImporte().toString().compareTo(facturaBI.getTotFactura().toString()) != 0) {
                valido = false;
                genericResponseRest.setError(true);
                genericResponseRest
                        .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_GEN));
            }

            if (validarNumFactura && !recuperarPasswdRest.getNumFactura().equalsIgnoreCase(facturaBI.getNumFactura())) {
                valido = false;
                genericResponseRest.setError(true);
                genericResponseRest
                        .addMsg(UtilsMessageEnum.lang.getMessage(Context.app.getUser().getLang(), FinalMessageKey.REST_RECUPERAR_PASS_ERR_GEN));
            }
        }

        LOGGER.info("[ACLIENTE] Recuperar pass: usuario valido");

        return valido;
    }

    private void updateCliente(RecuperarPasswdRestDTO recuperarPasswdRest, ClienteCCDTO clienteCC, ConnectionProfile connectionProfile)
            throws BusinessException, RuleException {
        ParamGSDTO paramGS;

        if (StringUtils.isBlank(clienteCC.getTxtEmail())) {
            clienteCC.setTxtEmail(recuperarPasswdRest.getMail());
        } else {
            if (!StringUtils.containsIgnoreCase(clienteCC.getTxtEmail(), recuperarPasswdRest.getMail())) {
                clienteCC.setTxtEmail(recuperarPasswdRest.getMail() + ", " + clienteCC.getTxtEmail());
            }
        }

        if (StringUtils.isBlank(clienteCC.getTxtNumtelf1()) && !StringUtils.isBlank(recuperarPasswdRest.getTelefono())
                && UtilsEnum.instance.esTelefono(recuperarPasswdRest.getTelefono())) {
            clienteCC.setTxtNumtelf1(recuperarPasswdRest.getTelefono());
        }

        if (StringUtils.isBlank(clienteCC.getTxtUsuarioWeb())) {
            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.REST_WCLIENTES_RECOVER_SET_MAIL);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                if (paramGS.getValor().equals("1")) {
                    clienteCC.setTxtUsuarioWeb(recuperarPasswdRest.getMail());
                } else {
                    clienteCC.setTxtUsuarioWeb(clienteCC.getId().toString());
                }
            } else {
                clienteCC.setTxtUsuarioWeb(clienteCC.getId().toString());
            }

            // Si está activa la intranet en gosbillin tenemos que crear el usuario en la intranet
            paramGS = paramGSService.obtenerParametro(FinalParamGSEnum.INTRANET_URL);
            if (paramGS != null && !StringUtils.isBlank(paramGS.getValor())) {
                userIntranetService.create(new UserIntranetDTO(clienteCC.getTxtUsuarioWeb(), connectionProfile.getId()));
            }
        }

        clienteCC.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));

        clienteCCService.updateClienteRecuperarPasswd(clienteCC);

        LOGGER.info("[ACLIENTE] Recuperar pass: actualizado");
    }
}
