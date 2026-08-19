package btvn.it213_ss6_ex2;

import btvn.it213_ss6_ex2.model.TransferRequest;
import btvn.it213_ss6_ex2.model.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.function.Function;

@SpringBootApplication
public class It213Ss6Ex2Application {

    private static final Logger log = LoggerFactory.getLogger(It213Ss6Ex2Application.class);

    public static void main(String[] args) {
        SpringApplication.run(It213Ss6Ex2Application.class, args);
    }

    @Bean
    public CommandLineRunner verifySpringAiToolRegistration(ApplicationContext context) {
        return args -> {
            log.info("===============================================================================");
            log.info(">>> VERIFYING SPRING AI TOOL FUNCTION BEAN REGISTRATION IN SPRING CONTEXT <<<");

            boolean containsBean = context.containsBean("bankTransferTool");
            log.info("Spring Context contains Bean 'bankTransferTool': {}", containsBean);

            if (containsBean) {
                Object bean = context.getBean("bankTransferTool");
                log.info("Bean Class: {}", bean.getClass().getName());
                log.info("Bean implements java.util.function.Function: {}", (bean instanceof Function));
                log.info("[Spring AI Tool Metadata] Registered Bean 'bankTransferTool' with Function description for LLM Tool calling.");

                @SuppressWarnings("unchecked")
                Function<TransferRequest, TransferResponse> tool = (Function<TransferRequest, TransferResponse>) bean;

                log.info("-------------------------------------------------------------------------------");
                log.info(">>> TEST RUN 1: Giao dịch đủ tiền (Số tiền = 2,000,000 VNĐ / Số dư ban đầu = 10,000,000 VNĐ) <<<");
                TransferResponse res1 = tool.apply(new TransferRequest("123456789", "987654321", new BigDecimal("2000000"), "Chuyen tien hoc phi"));
                log.info("[Core Banking Tool Result] Status={}, TransactionId={}, Message='{}', RemainingBalance={}",
                        res1.status(), res1.transactionId(), res1.message(), res1.remainingBalance());

                log.info("-------------------------------------------------------------------------------");
                log.info(">>> TEST RUN 2: Giao dịch thiếu tiền (Số tiền = 50,000,000 VNĐ / Số dư còn lại = 8,000,000 VNĐ) <<<");
                TransferResponse res2 = tool.apply(new TransferRequest("123456789", "987654321", new BigDecimal("50000000"), "Mua xe o to"));
                log.info("[Core Banking Tool Result] Status={}, TransactionId={}, Message='{}', RemainingBalance={}",
                        res2.status(), res2.transactionId(), res2.message(), res2.remainingBalance());
            }

            log.info("===============================================================================");
        };
    }
}
