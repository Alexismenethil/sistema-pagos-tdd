package pe.edu.unsch.is489.pagos.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class PaymentService {

    private static final BigDecimal TAX_MULTIPLIER = new BigDecimal("1.18");
    private static final BigDecimal MINIMUM_PAYMENT = new BigDecimal("1.00");
    private static final BigDecimal DAILY_LIMIT = new BigDecimal("5000.00");

    private final RefundGateway refundGateway;

    public PaymentService(RefundGateway refundGateway) {
        this.refundGateway = Objects.requireNonNull(refundGateway);
    }

    public BigDecimal calculateTotal(BigDecimal subtotal) {
        Objects.requireNonNull(subtotal);

        return subtotal
                .multiply(TAX_MULTIPLIER)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void validatePayment(BigDecimal amount, BigDecimal dailyAccumulated) {
        Objects.requireNonNull(amount);
        Objects.requireNonNull(dailyAccumulated);

        validateMinimumAmount(amount);
        validateDailyLimit(amount, dailyAccumulated);
    }

    public RefundReceipt refund(
            String transactionId,
            BigDecimal originalPayment,
            BigDecimal refundAmount
    ) {
        Objects.requireNonNull(transactionId);
        Objects.requireNonNull(originalPayment);
        Objects.requireNonNull(refundAmount);

        validateRefund(originalPayment, refundAmount);

        refundGateway.registerRefund(transactionId, refundAmount);

        return new RefundReceipt(transactionId, refundAmount, "APROBADO");
    }

    private void validateMinimumAmount(BigDecimal amount) {
        if (amount.compareTo(MINIMUM_PAYMENT) < 0) {
            throw new IllegalArgumentException("El monto mínimo de pago es S/ 1.00");
        }
    }

    private void validateDailyLimit(BigDecimal amount, BigDecimal dailyAccumulated) {
        BigDecimal updatedDailyAmount = dailyAccumulated.add(amount);

        if (updatedDailyAmount.compareTo(DAILY_LIMIT) > 0) {
            throw new IllegalArgumentException("El pago supera el límite diario de S/ 5000.00");
        }
    }

    private void validateRefund(BigDecimal originalPayment, BigDecimal refundAmount) {
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El reembolso debe ser mayor que cero");
        }

        if (refundAmount.compareTo(originalPayment) > 0) {
            throw new IllegalArgumentException("El reembolso no puede superar el monto original");
        }
    }
}
