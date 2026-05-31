package pe.edu.unsch.is489.pagos.service;

import java.math.BigDecimal;

public record RefundReceipt(
        String transactionId,
        BigDecimal amount,
        String status
) {
}
