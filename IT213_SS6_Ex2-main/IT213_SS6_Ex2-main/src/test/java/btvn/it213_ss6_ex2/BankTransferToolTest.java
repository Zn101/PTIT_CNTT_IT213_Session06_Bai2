package btvn.it213_ss6_ex2;

import btvn.it213_ss6_ex2.model.TransferRequest;
import btvn.it213_ss6_ex2.model.TransferResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BankTransferToolTest {

    @Autowired
    private Function<TransferRequest, TransferResponse> bankTransferTool;

    @Test
    @DisplayName("Kiểm tra đăng ký Bean bankTransferTool trong Spring Context")
    void testBeanRegistration() {
        assertNotNull(bankTransferTool, "Bean bankTransferTool phải được inject thành công từ Spring Context");
    }

    @Test
    @DisplayName("Kiểm tra giao dịch thành công khi đủ số dư")
    void testTransferSufficientBalance() {
        TransferRequest request = new TransferRequest(
                "123456789",
                "987654321",
                new BigDecimal("1000000"),
                "Thanh toan tien dien"
        );

        TransferResponse response = bankTransferTool.apply(request);

        assertNotNull(response);
        assertEquals("SUCCESS", response.status());
        assertNotNull(response.transactionId());
        assertTrue(response.transactionId().startsWith("TXN-"));
        assertTrue(response.message().contains("thành công"));
        assertNotNull(response.remainingBalance());
    }

    @Test
    @DisplayName("Kiểm tra giao dịch thất bại khi thiếu số dư")
    void testTransferInsufficientBalance() {
        TransferRequest request = new TransferRequest(
                "123456789",
                "987654321",
                new BigDecimal("999000000"),
                "Chuyen tien vuot so du"
        );

        TransferResponse response = bankTransferTool.apply(request);

        assertNotNull(response);
        assertEquals("FAILED", response.status());
        assertNull(response.transactionId());
        assertTrue(response.message().contains("không đủ"));
    }
}
