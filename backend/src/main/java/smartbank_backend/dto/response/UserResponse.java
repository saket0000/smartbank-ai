package smartbank_backend.dto.response;

import lombok.Getter;
import lombok.AllArgsConstructor;
import smartbank_backend.enums.Role;
import smartbank_backend.enums.UserStatus;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String fullName;

    private String email;

    private String phoneNumber;

    private Role role;

    private UserStatus status;

    private Instant createdAt;
}