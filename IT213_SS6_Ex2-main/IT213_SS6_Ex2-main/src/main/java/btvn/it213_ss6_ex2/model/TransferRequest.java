package btvn.it213_ss6_ex2.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.math.BigDecimal;

/**
 * Request DTO đại diện cho yêu cầu chuyển khoản từ người dùng / LLM.
 */
public record TransferRequest(
        @JsonPropertyDescription("Số tài khoản nguồn thực hiện chuyển tiền (ví dụ: '123456789')")
        String sourceAccount,

        @JsonPropertyDescription("Số tài khoản thụ hưởng nhận tiền (ví dụ: '987654321')")
        String targetAccount,

        @JsonPropertyDescription("Số tiền cần chuyển (đơn vị: VNĐ), ví dụ: 500000")
        BigDecimal amount,

        @JsonPropertyDescription("Nội dung chuyển khoản (ví dụ: 'Chuyen tien thanh toan hoa don')")
        String description
) {}
