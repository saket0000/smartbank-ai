package smartbank_backend.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {

    private final SecureRandom random = new SecureRandom();

    public String generate() {

        long number = 100_000_000_000L
                + random.nextLong(900_000_000_000L);

        return String.valueOf(number);
    }
}