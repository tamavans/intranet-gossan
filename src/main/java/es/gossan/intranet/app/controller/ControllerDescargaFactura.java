package es.gossan.intranet.app.controller;

import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.intranet.app.service.FacturaBIService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.AESEnum;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.it.data.bi.FacturaBIBeGossanService;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerDescargaFactura {

    private static Logger LOGGER = LogManager.getLogger(ControllerDescargaFactura.class);

    @Autowired
    FacturaBIService facturaBIService;

    @Autowired
    ParamGSService paramGSService;

    @Autowired
    FacturaBIBeGossanService facturaBIBeGossanService;

    @RequestMapping(value = "/descarga-factura/{id}/{tokenId}/{filename}", method = RequestMethod.GET, produces = MediaType.APPLICATION_PDF_VALUE)
    public @ResponseBody HttpEntity<byte[]> descargaFactura(@PathVariable String id, @PathVariable String tokenId, @PathVariable String filename,
            HttpServletResponse response) {
        try {
            FacturaBIDTO facturaBI = null;
            List<FacturaBIDTO> listFacturaBI = null;
            HttpHeaders headers = null;

            facturaBI = new FacturaBIDTO();
            facturaBI.setClienteDTO(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
            facturaBI.setId(Long.parseLong(AESEnum.instance.decode(id)));

            listFacturaBI = facturaBIService.find(facturaBI);

            if (listFacturaBI != null && !listFacturaBI.isEmpty()) {
                headers = new HttpHeaders();
                headers.setContentDisposition(ContentDisposition.builder("attachment").filename(filename).build());

                return new HttpEntity<byte[]>(facturaBIBeGossanService.imprimeFactura(listFacturaBI.get(0)), headers);
            } else {
                throw new RuleException("Factura no encontrada.");
            }
        } catch (RuleException e) {
            LOGGER.error(e.getMessage(), e);
            throw new UnprocessableEntity(e.getMessage());
        } catch (BusinessException e) {
            LOGGER.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
