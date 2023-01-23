package es.gossan.intranet.app.enumerated;

public enum FacturaIndEstadoEnum {
    FACTURA_PAGO_NO_ACTIVO(0),

    FACTURA_EN_DEUDA_PAGO_ACTIVO(1),

    FACTURA_EN_DEUDA_PAGO_NO_ACTIVO(2),

    ;

    private int value;

    private FacturaIndEstadoEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static FacturaIndEstadoEnum fromValue(int value) {
        for (FacturaIndEstadoEnum item : FacturaIndEstadoEnum.values()) {
            if (item.getValue() == value)
                return item;
        }
        return null;
    }
}
