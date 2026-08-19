package btvn.it213_ss6_ex2.config;

import btvn.it213_ss6_ex2.model.TransferRequest;
import btvn.it213_ss6_ex2.model.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

/**
 * Cấu hình đăng ký Spring Bean Function 'bankTransferTool' phục vụ Spring AI Tool calling.
 */
@Configuration
public class BankTransferConfig {

    private static final Logger log = LoggerFactory.getLogger(BankTransferConfig.class);

    // Giả lập số dư tài khoản nguồn mặc định cố định: 10,000,000 VNĐ
    private final AtomicReference<BigDecimal> mockSourceBalance = new AtomicReference<>(new BigDecimal("10000000"));

    @Bean(name = "bankTransferTool")
    @Description("Công cụ đóng gói nghiệp vụ chuyển khoản ngân hàng của Core Banking (Core Banking Transfer Tool). " +
                 "Kiểm tra số dư tài khoản nguồn, thực hiện trừ tiền và chuyển sang tài khoản đích. " +
                 "Trả về trạng thái SUCCESS kèm transactionId ngẫu nhiên nếu đủ tiền, hoặc FAILED nếu thiếu tiền.")
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            log.info("[Core Banking Tool] Nhận yêu cầu chuyển tiền: Tài khoản nguồn={}, Tài khoản đích={}, Số tiền={} VNĐ, Nội dung='{}'",
                    request.sourceAccount(), request.targetAccount(), request.amount(), request.description());

            if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
                return new TransferResponse(
                        "FAILED",
                        null,
                        "Số tiền chuyển khoản không hợp lệ (phải lớn hơn 0 VNĐ).",
                        mockSourceBalance.get()
                );
            }

            // Kiểm tra số dư tài khoản nguồn
            BigDecimal currentBalance = mockSourceBalance.get();
            if (currentBalance.compareTo(request.amount()) < 0) {
                log.warn("[Core Banking Tool] Giao dịch THẤT BẠI: Số dư hiện tại ({}) không đủ để chuyển ({})",
                        currentBalance, request.amount());

                return new TransferResponse(
                        "FAILED",
                        null,
                        "Số dư tài khoản nguồn (" + currentBalance + " VNĐ) không đủ để thực hiện giao dịch chuyển " + request.amount() + " VNĐ.",
                        currentBalance
                );
            }

            // Đủ tiền: thực hiện trừ tiền và sinh transactionId ngẫu nhiên
            BigDecimal newBalance = currentBalance.subtract(request.amount());
            mockSourceBalance.set(newBalance);
            String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            log.info("[Core Banking Tool] Giao dịch THÀNH CÔNG. Mã giao dịch: {}, Số dư mới: {} VNĐ",
                    transactionId, newBalance);

            return new TransferResponse(
                    "SUCCESS",
                    transactionId,
                    "Chuyển tiền thành công " + request.amount() + " VNĐ đến tài khoản " + request.targetAccount() + ".",
                    newBalance
            );
        };
    }
}
