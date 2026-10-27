package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.test.esdp.model.User;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class UserAdminView {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private User.Role role;
    private boolean emailVerified;
    private boolean active;
    private LocalDateTime createdAt;

    public static UserAdminView from(User user) {
        return UserAdminView.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .emailVerified(Boolean.TRUE.equals(user.getIsEmailVerified()))
                .active(Boolean.TRUE.equals(user.getIsActive()))
                .createdAt(user.getCreatedAt())
                .build();
    }
}