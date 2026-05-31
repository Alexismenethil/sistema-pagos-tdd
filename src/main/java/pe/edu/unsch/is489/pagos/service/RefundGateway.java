package pe.edu.unsch.is489.pagos.service;

import java.math.BigDecimal;

public interface RefundGateway {

    void registerRefund(String transactionId, BigDecimal amount);
}
