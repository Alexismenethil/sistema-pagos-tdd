package pe.edu.unsch.is489.pagos.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private RefundGateway refundGateway;

    private PaymentService service;

    @BeforeEach
    void setUp() {
        service = new PaymentService(refundGateway);
    }

    @Test
    void debeCalcularTotalConImpuestoDelDieciochoPorCiento() {
        BigDecimal total = service.calculateTotal(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("118.00"), total);
    }

    @Test
    void debeRechazarPagoMenorAlMontoMinimo() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.validatePayment(
                        new BigDecimal("0.50"),
                        new BigDecimal("0.00")
                )
        );

        assertEquals("El monto mínimo de pago es S/ 1.00", exception.getMessage());
    }

    @Test
    void debeRechazarPagoQueSupereElLimiteDiario() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.validatePayment(
                        new BigDecimal("200.00"),
                        new BigDecimal("4900.00")
                )
        );

        assertEquals("El pago supera el límite diario de S/ 5000.00", exception.getMessage());
    }

    @Test
    void debeRegistrarUnReembolsoValidoUsandoMockito() {
        RefundReceipt receipt = service.refund(
                "TX-001",
                new BigDecimal("100.00"),
                new BigDecimal("40.00")
        );

        assertEquals("TX-001", receipt.transactionId());
        assertEquals(new BigDecimal("40.00"), receipt.amount());
        assertEquals("APROBADO", receipt.status());

        verify(refundGateway).registerRefund("TX-001", new BigDecimal("40.00"));
    }

    @Test
    void noDebeRegistrarUnReembolsoMayorAlPagoOriginal() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.refund(
                        "TX-002",
                        new BigDecimal("100.00"),
                        new BigDecimal("120.00")
                )
        );

        assertEquals("El reembolso no puede superar el monto original", exception.getMessage());

        verifyNoInteractions(refundGateway);
    }
}
