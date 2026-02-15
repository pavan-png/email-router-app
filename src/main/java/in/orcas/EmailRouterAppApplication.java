package in.orcas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EmailRouterAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmailRouterAppApplication.class, args);
        System.out.println("========================================");
        System.out.println("Email Router Application Started");
        System.out.println("Access Dashboard: http://localhost:8080");
        System.out.println("========================================");
    }
}
