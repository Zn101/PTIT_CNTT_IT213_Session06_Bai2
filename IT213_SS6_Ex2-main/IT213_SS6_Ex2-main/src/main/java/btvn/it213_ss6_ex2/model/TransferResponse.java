package btvn.it213_ss6_ex2.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.math.BigDecimal;

/**
 * Response DTO đại diện cho kết quả xử lý chuyển khoản từ Core Banking.
 */
public record TransferResponse(
        @JsonPropertyDescription("Trạng thái của giao dịch: 'SUCCESS' (Thành công) hoặc 'FAILED' (Thất bại)")
        String status,

        @JsonPropertyDescription("Mã giao dịch ngẫu nhiên duy nhất (UUID) do Core Banking cấp nếu chuyển khoản thành công")
        String transactionId,

        @JsonPropertyDescription("Thông báo chi tiết về kết quả xử lý từ hệ thống Core Banking")
        String message,

        @JsonPropertyDescription("Số dư còn lại của tài khoản nguồn sau khi xử lý giao dịch")
        BigDecimal remainingBalance
) {}
