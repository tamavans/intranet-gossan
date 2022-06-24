package es.gossan.intranet.app.util;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;
import es.gossan.intranet.app.dto.BolsaRestDTO;
import es.gossan.intranet.app.dto.ClienteRestDTO;
import es.gossan.intranet.app.dto.DetalleLlamadasRestDTO;
import es.gossan.intranet.app.dto.DireccionRestDTO;
import es.gossan.intranet.app.dto.FacturaConceptoRestDTO;
import es.gossan.intranet.app.dto.FacturaRestDTO;
import es.gossan.intranet.app.dto.PaqueteRestDTO;
import es.gossan.intranet.app.dto.PeriodoRestDTO;
import es.gossan.intranet.app.dto.ResumenLlamadasRestDTO;
import es.gossan.intranet.app.dto.SuspensionRestDTO;
import es.gossan.intranet.app.dto.TelefonoRestDTO;

public class ConvertDTO {

    // private static Logger LOGGER = LogManager.getLogger(ConvertDTO.class);

    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_PROVINCIA = 1;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_INTERPROVINCIA = 2;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_INTERNACIONAL = 3;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_MOVILES = 4;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_LOCAL_INTERNET = 5;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_INTERNACIONAL_MOVIL = 6;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_SMS = 7;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_DATOS = 8;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_DATOS_ROAMING = 10;
    private static final int TIPO_LLAMADA_CABLEMOVIL = 10;
    private static final int TIPO_LLAMADA_IONMOBILE = 11;
    private static final int TIPO_LLAMADA_LEMON = 12;
    private static final int TIPO_LLAMADA_MASMOVIL = 13;
    @SuppressWarnings("unused")
    private static final int TIPO_LLAMADA_ESPECIAL_60 = 60;

    ConvertDTO() {

    }

    public static ClienteRestDTO convert(ClienteCCDTO clienteCC) {
        String aux = null;
        ClienteRestDTO clienteRest = new ClienteRestDTO();

        clienteRest.setId(clienteCC.getId());

        clienteRest.setName(clienteCC.getTxtNombre());

        aux = clienteCC.getTxtApellido();
        if (!StringUtils.isBlank(aux)) {
            clienteRest.setName(clienteRest.getName() + " " + aux);
        }

        aux = clienteCC.getTxtLastApellido();
        if (!StringUtils.isBlank(aux)) {
            clienteRest.setName(clienteRest.getName() + " " + aux);
        }

        clienteRest.setDni(clienteCC.getTxtIndfiscal());

        aux = clienteCC.getTxtNumtelf1();
        if (!StringUtils.isBlank(aux)) {
            clienteRest.setTelefonos(aux);
        }

        aux = clienteCC.getTxtNumtelf2();
        if (!StringUtils.isBlank(aux)) {
            if (!StringUtils.isBlank(clienteRest.getTelefonos())) {
                clienteRest.setTelefonos(clienteRest.getTelefonos() + ", " + aux);
            } else {
                clienteRest.setTelefonos(aux);
            }
        }

        clienteRest.setMail(clienteCC.getTxtEmail());

        aux = clienteCC.getTxtNumformatopago();
        if (!StringUtils.isBlank(aux)) {
            try {
                clienteRest.setDatosBancarios(aux.substring(0, 4) + "-" + aux.substring(4, 8) + "-**-" + aux.substring(10, 16) + "****");
            } catch (Exception ex) {
                clienteRest.setDatosBancarios("-");
            }
        }

        for (DireccionClienteCCDTO direccionClienteCcDto : clienteCC.getDirecciones()) {
            if (direccionClienteCcDto.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.FACTURACION.getValor()) {
                clienteRest.setDireccionFacturacion(new DireccionRestDTO());
                clienteRest.getDireccionFacturacion()
                        .setCalle(direccionClienteCcDto.getDireccion().getTipoCalle().getName() + direccionClienteCcDto.getDireccion().getTxtCalle());
                clienteRest.getDireccionFacturacion().setCodigoPostal(direccionClienteCcDto.getDireccion().getCodPostal());
                clienteRest.getDireccionFacturacion().setLocalidad(direccionClienteCcDto.getDireccion().getLocalidad().getName());
                clienteRest.getDireccionFacturacion().setProvincia(direccionClienteCcDto.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
                clienteRest.getDireccionFacturacion()
                        .setPais(direccionClienteCcDto.getDireccion().getLocalidad().getProvinciaGEDTO().getPaisGEDTO().getName());
                break;
            }
        }

        return clienteRest;
    }

    public static PaqueteRestDTO convertToPaqueteRestDTO(AbonadosCCDTO abonadosCC) {
        PaqueteRestDTO paqueteRest = new PaqueteRestDTO();

        paqueteRest.setCodCliente(abonadosCC.getCliente().getId());
        paqueteRest.setCodAbonado(abonadosCC.getId());
        paqueteRest.setTxtAbonado(abonadosCC.getTxtTerminal());
        paqueteRest.setNombre(abonadosCC.getPaquete().getName());
        paqueteRest.setDireccion(new DireccionRestDTO());
        paqueteRest.getDireccion().setCalle(abonadosCC.getDireccion().getTipoCalle().getName() + abonadosCC.getDireccion().getTxtCalle());
        paqueteRest.getDireccion().setLocalidad(abonadosCC.getDireccion().getLocalidad().getName());
        paqueteRest.getDireccion().setCodigoPostal(abonadosCC.getDireccion().getCodPostal());
        paqueteRest.getDireccion().setProvincia(abonadosCC.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
        paqueteRest.getDireccion().setPais(abonadosCC.getDireccion().getLocalidad().getProvinciaGEDTO().getPaisGEDTO().getName());
        paqueteRest.setTxtPlanTarifario(abonadosCC.getPlanTarifario().getName());

        return paqueteRest;
    }

    public static TelefonoRestDTO convertToTelefonoRestDTO(AbonadosCCDTO abonadosCC) {
        TelefonoRestDTO telefonoRest = new TelefonoRestDTO();

        telefonoRest.setTelefono(abonadosCC.getTxtTerminal());
        telefonoRest.setFecBaja(abonadosCC.getFecBaja());

        return telefonoRest;
    }

    public static SuspensionRestDTO convertToSuspensionRestDTO(AbonadoServicioCCDTO abonadoServicioCC) {
        SuspensionRestDTO suspension = new SuspensionRestDTO();

        suspension.setCodAbonado(
                abonadoServicioCC.getAbonado() != null && abonadoServicioCC.getAbonado().getId() != null ? abonadoServicioCC.getAbonado().getId()
                        : null);
        suspension.setFechaInicio(abonadoServicioCC.getFecDesde());
        suspension.setFechaFin(abonadoServicioCC.getFecHasta());

        return suspension;
    }

    public static FacturaRestDTO convert(FacturaBIDTO facturaBI) {
        FacturaRestDTO facturaRest = new FacturaRestDTO();

        facturaRest.setFecha(facturaBI.getFecEmision());
        facturaRest.setMinFecha(facturaBI.getFecEmision());
        facturaRest.setNumFactura(facturaBI.getNumFactura());
        facturaRest.setTotal(facturaBI.getTotFactura());
        facturaRest.setId(facturaBI.getId());
        facturaRest.setTipo(facturaBI.getTipDocum());
        facturaRest.setImpuesto(facturaBI.getAcumIva());

        if (facturaBI.getConceptos() != null) {
            facturaRest.setConceptos(new ArrayList<>());
            for (FacturaConceptoBIDTO facturaConceptoBILoop : facturaBI.getConceptos()) {
                facturaRest.getConceptos().add(ConvertDTO.convert(facturaConceptoBILoop));
            }
        }

        return facturaRest;
    }

    public static FacturaConceptoRestDTO convert(FacturaConceptoBIDTO facturaConceptoBI) {
        FacturaConceptoRestDTO facturaConceptoRest = new FacturaConceptoRestDTO();

        facturaConceptoRest.setNombre(StringUtils.trim(facturaConceptoBI.getDesConcepto()));
        facturaConceptoRest.setCantidad(facturaConceptoBI.getNumUnidades());
        facturaConceptoRest.setImporte(facturaConceptoBI.getImpConcepto());

        return facturaConceptoRest;
    }

    public static PeriodoRestDTO convert(PeriodosBIDTO periodosBI) {
        PeriodoRestDTO periodoRest = new PeriodoRestDTO();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        periodoRest.setCodPeriodo(periodosBI.getId());
        periodoRest.setRango(new StringBuilder("[ ").append(sdf.format(periodosBI.getFecDesde())).append(" - ")
                .append(sdf.format(periodosBI.getFecHasta())).append(" ]").toString());

        return periodoRest;
    }

    public static List<ResumenLlamadasRestDTO> convertToResumenLLamadasRestDTO(AcumuladoRADTO acumuladoRA) {
        List<ResumenLlamadasRestDTO> listResumenLlamadasRest = new ArrayList<>();
        ResumenLlamadasRestDTO resumenLlamadasRest;

        resumenLlamadasRest = new ResumenLlamadasRestDTO();

        resumenLlamadasRest.setTarifa(acumuladoRA.getFrajaHoraria().getName());
        resumenLlamadasRest.setDestino(acumuladoRA.getTipoLlamada().getName());
        resumenLlamadasRest.setImporte(acumuladoRA.getImpLlamada());

        if (acumuladoRA.getTipoLlamada().getId() == TIPO_LLAMADA_SMS) {
            resumenLlamadasRest.setDuracion(null);
            resumenLlamadasRest.setNumLlamadas(acumuladoRA.getNumLlamadas());
        } else if (acumuladoRA.getTipoLlamada().getId() == TIPO_LLAMADA_DATOS) {
            resumenLlamadasRest.setDuracion(txtConsumoDato(acumuladoRA.getNumSegundos() + acumuladoRA.getDurLlamadas2()));
            resumenLlamadasRest.setNumLlamadas(null);
        } else {
            resumenLlamadasRest.setDuracion(seg2Hor2(acumuladoRA.getNumSegundos()));
            resumenLlamadasRest.setNumLlamadas(acumuladoRA.getNumLlamadas());
        }

        listResumenLlamadasRest.add(resumenLlamadasRest);

        // Para los ra_acumulados 10, 11, 12 y 13 añado una nueva entrada
        if ((acumuladoRA.getTipoLlamada().getId() == TIPO_LLAMADA_CABLEMOVIL //
                || acumuladoRA.getTipoLlamada().getId() == TIPO_LLAMADA_IONMOBILE //
                || acumuladoRA.getTipoLlamada().getId() == TIPO_LLAMADA_LEMON //
                || acumuladoRA.getTipoLlamada().getId() == TIPO_LLAMADA_MASMOVIL) //
                && acumuladoRA.getNumConexiones() > 0) {

            resumenLlamadasRest = new ResumenLlamadasRestDTO();

            resumenLlamadasRest.setTarifa(acumuladoRA.getFrajaHoraria().getName());
            resumenLlamadasRest.setDestino(acumuladoRA.getTipoLlamada().getName());
            resumenLlamadasRest.setImporte(0d);
            resumenLlamadasRest.setDuracion(txtConsumoDato(acumuladoRA.getDurLlamadas2()));
            resumenLlamadasRest.setNumLlamadas(acumuladoRA.getNumConexiones());

            listResumenLlamadasRest.add(resumenLlamadasRest);
        }

        return listResumenLlamadasRest;
    }

    private static boolean isSMS(LlamadaRADTO llamadaRA) {
        return StringUtils.contains(StringUtils.upperCase(llamadaRA.getDesDestino()), "SMS")
                || llamadaRA.getTipoLlamada().getId() == TIPO_LLAMADA_SMS;
    }

    private static boolean isLlamadaDatos(LlamadaRADTO llamadaRA) {
        return (StringUtils.equals(llamadaRA.getDurLlamada(), "000000") //
                && llamadaRA.getDurLlamada2() > 0) //
                || (StringUtils.equals(llamadaRA.getDurLlamada(), "000000") //
                        && llamadaRA.getDurLlamada2() == 0 //
                        && !StringUtils.contains(StringUtils.upperCase(llamadaRA.getDesDestino()), "SMS") //
                        && llamadaRA.getTipoLlamada().getId() != TIPO_LLAMADA_SMS);
    }

    public static DetalleLlamadasRestDTO convertToDetalleLlamadasRESTDTO(LlamadaRADTO llamadaRA) {
        DetalleLlamadasRestDTO detalleLlamadasRest = new DetalleLlamadasRestDTO();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        detalleLlamadasRest.setNumDestino(llamadaRA.getNumLlamado());
        detalleLlamadasRest.setFecha(sdf.format(llamadaRA.getFecInillamada()));
        detalleLlamadasRest.setTarifa(llamadaRA.getFranjaHoraria().getName());

        if (isLlamadaDatos(llamadaRA)) {
            detalleLlamadasRest.setDuracionLlamada(txtConsumoDato(llamadaRA.getDurLlamada2()));
            detalleLlamadasRest.setDestino(llamadaRA.getDesDestino());
        } else {
            if (isSMS(llamadaRA)) {
                if (hor2Seg(llamadaRA.getDurLlamada()) > 0) {
                    detalleLlamadasRest.setDuracionLlamada(String.valueOf(hor2Seg(llamadaRA.getDurLlamada())));
                } else {
                    detalleLlamadasRest.setDuracionLlamada("1");
                }

                if (StringUtils.isBlank(detalleLlamadasRest.getDestino())) {
                    detalleLlamadasRest.setDestino("SMS");
                } else {
                    detalleLlamadasRest.setDestino(llamadaRA.getDesDestino());
                }
            } else {
                detalleLlamadasRest.setDuracionLlamada(seg2Hor2(hor2Seg(llamadaRA.getDurLlamada())));
                detalleLlamadasRest.setDestino(llamadaRA.getDesDestino());
            }
        }

        detalleLlamadasRest.setImporte(llamadaRA.getImpNeto());

        return detalleLlamadasRest;
    }

    public static BolsaRestDTO convert(BolsasMKRADTO bolsasMKRA) {
        BolsaRestDTO bolsaRest = new BolsaRestDTO();

        bolsaRest.setId(bolsasMKRA.getId());
        // v.setCompartida(rs.getInt("TIP_VALOR") == 3); // No lo asigno, he buscado y no veo que se use

        // unidades iniciales Condicion compartida en BOLSASMINUTOSRABUSINESS ( minutos o megas)
        if (bolsasMKRA.getNumMinutos().longValue() > 100000) {
            bolsaRest.setTotal((double) bolsasMKRA.getNumMinutos() / 1024);
            bolsaRest.setIndTipo(1);
        } else {
            bolsaRest.setTotal((double) bolsasMKRA.getNumMinutos());
            bolsaRest.setIndTipo(0);
        }

        bolsaRest.setName(bolsasMKRA.getTxtWeb());

        return bolsaRest;
    }

    private static String txtConsumoDato(double pConsumo) {
        NumberFormat vDF2 = new DecimalFormat("#,###,##0.00");

        if (pConsumo < 1024) {
            return vDF2.format(pConsumo).replace(",", ".") + " KB";
        } else {
            // Calculamos los MB
            pConsumo = pConsumo / 1024;

            if (pConsumo < 1024) {
                return vDF2.format(pConsumo).replace(",", ".") + " MB";
            } else {
                // Calculamos los GB
                pConsumo = pConsumo / 1024;

                return vDF2.format(pConsumo).replace(",", ".") + " GB";
            }
        }
    }

    /**
     * Devuelve una cadena con el formato HHh MIm SSs
     * 
     * @param lnValue
     *            Segundos a formatear
     * @return
     */
    private static String seg2Hor2(long lnValue) { // OK
        String lcStr = "00:00:00";
        String lcSign = (lnValue >= 0 ? " " : "-");
        lnValue = lnValue * (lnValue >= 0 ? 1 : -1);

        if (lnValue > 0) {
            long lnHor = (lnValue / 3600);
            long lnHor1 = (lnValue % 3600);
            long lnMin = (lnHor1 / 60);
            long lnSec = (lnHor1 % 60);

            lcStr = lcSign + (lnHor < 10 ? "0" : "") + lnHor + "h " + (lnMin < 10 ? "0" : "") + lnMin + "m " + (lnSec < 10 ? "0" : "") + lnSec + "s";
        }

        return lcStr;
    }

    /**
     * Calcula el número de segundos de una hora dada.
     * 
     * @param pHora
     *            Hora a pasar a segundos. El formato será HH:MI:SS o HHMISS
     * @return
     */
    private static int hor2Seg(String pHora) {
        pHora = pHora.replace(":", "");

        return Integer.parseInt(pHora.substring(0, 2)) * 3600 + Integer.parseInt(pHora.substring(2, 4)) * 60
                + Integer.parseInt(pHora.substring(4, 6));
    }
}
