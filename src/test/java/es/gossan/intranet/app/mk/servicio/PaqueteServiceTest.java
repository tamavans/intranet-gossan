package es.gossan.intranet.app.mk.servicio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Lazy;

import es.gossan.intranet.BasicIntranetTest;
import es.gossan.intranet.core.exceptions.BusinessException;
import es.gossan.intranet.core.exceptions.RuleException;

@SpringBootTest
public class PaqueteServiceTest extends BasicIntranetTest {

    @Autowired
    @Lazy
    // private PaqueteService paqueteService;

    @Test
    public void test() throws RuleException, BusinessException {
        // List<PaqueteDTO> list = paqueteService.find(new PaqueteDTO());
        // assertNotNull(list);
        // Assert.notEmpty(list, "No hay paquetes ??");
    }

}
