package com.edu.one.test.Application.dto.responseDto;

import lombok.Builder;
import lombok.Data;
import java.util.Set;

@Data
@Builder
public class UserResponseDto {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Set<String> roles;
}
