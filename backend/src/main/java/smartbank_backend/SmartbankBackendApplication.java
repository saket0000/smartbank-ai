package smartbank_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication
public class SmartbankBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartbankBackendApplication.class, args);
	}

}
