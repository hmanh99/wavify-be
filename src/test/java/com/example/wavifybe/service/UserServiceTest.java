package com.example.wavifybe.service;

import com.example.wavifybe.dto.response.UserResponse;
import com.example.wavifybe.entity.User;
import com.example.wavifybe.entity.UserRole;
import com.example.wavifybe.mapper.UserMapper;
import com.example.wavifybe.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    UserMapper userMapper;
    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    @Test
    void getUsers_returnsPagedUsersSortedByCreatedAtDesc() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("u@example.com");
        user.setRole(UserRole.USER);

        UserResponse dto = UserResponse.builder().id(user.getId()).email(user.getEmail()).build();
        Pageable expectedPageable = PageRequest.of(0, 20, Sort.by("createdAt").descending());

        when(userRepository.findAll(expectedPageable))
                .thenReturn(new PageImpl<>(List.of(user), expectedPageable, 1));
        when(userMapper.toUserResponse(user)).thenReturn(dto);

        Page<UserResponse> result = userService.getUsers(0, 20);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.getSize()).isEqualTo(20);
        verify(userRepository).findAll(expectedPageable);
    }
}
