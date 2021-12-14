package es.gossan.intranet.app.controller.clients.emagina;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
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

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.intranet.app.service.IncidenciaSPService;
import es.gossan.intranet.app.service.ParamGSService;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.InternalErrorException;
import es.gossan.intranet.core.exceptions.RuleException;
import es.gossan.intranet.core.exceptions.UnprocessableEntity;
import es.gossan.intranet.it.data.re.ReportingREBeGossanService;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class ControllerDescargaIncidencia {

    private static Logger LOGGER = LogManager.getLogger(ControllerDescargaIncidencia.class);

    @Autowired
    IncidenciaSPService incidenciasSPService;

    @Autowired
    ParamGSService paramGSService;

    @Autowired
    ReportingREBeGossanService reportingREBeGossanService;

    @RequestMapping(value = "/descarga-incidencia/{id}/{tokenId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_PDF_VALUE)
    public @ResponseBody HttpEntity<byte[]> descargaIncidencia(@PathVariable String id, @PathVariable String tokenId) {
        try {
            IncidenciasSPDTO incidenciasSP = null;
            List<IncidenciasSPDTO> listIncidenciasSPDTO = null;
            ReportingDTO reporting = null;
            String nombreInforme = null;
            HttpHeaders headers;

            incidenciasSP = new IncidenciasSPDTO();
            incidenciasSP.setCliente(new ClienteCCDTO(Context.app.getUser().getCodCliente()));
            incidenciasSP.setId(Long.parseLong(id));

            listIncidenciasSPDTO = incidenciasSPService.incidenciasDeFacturas(incidenciasSP);

            if (listIncidenciasSPDTO != null && !listIncidenciasSPDTO.isEmpty()) {
                nombreInforme = "carta_impago.jrxml";
                if (StringUtils.equalsIgnoreCase("ES", Context.app.getUser().getLang())) {
                    nombreInforme = "carta_impago_es_ES.jrxml";
                }

                reporting = new ReportingDTO();
                reporting.setFieldItem(new ArrayList<>());
                reporting.getFieldItem().add(new FieldItemDTO(0, "COD_INCIDENCIA", id));
                reporting.setName(nombreInforme);
                reporting.setTipo(TipoReportingEnum.PDF);

                headers = new HttpHeaders();
                headers.setContentDisposition(ContentDisposition.builder("attachment").filename("carta_impagament.pdf").build());

                return new HttpEntity<>(reportingREBeGossanService.generarInforme(reporting).getStream(), headers);
            } else {
                throw new RuleException("Incidencia no encontrada.");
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
