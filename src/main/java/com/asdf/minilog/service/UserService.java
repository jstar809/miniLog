package com.asdf.minilog.service;

import com.asdf.minilog.dto.UserRequestDto;
import com.asdf.minilog.dto.UserResponseDto;
import com.asdf.minilog.entity.Role;
import com.asdf.minilog.entity.User;
import com.asdf.minilog.exception.NotAuthorizedException;
import com.asdf.minilog.exception.UserNotFoundException;
import com.asdf.minilog.repository.UserRepository;
import com.asdf.minilog.security.MiniLongUserDeatils;
import com.asdf.minilog.util.EntityDtoMapper;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getUsers() {
        return userRepository.findAll().stream()
                .map(EntityDtoMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<UserResponseDto> getUser(Long userId) {
        return userRepository.findById(userId).map(EntityDtoMapper::toDto);
    }

    public UserResponseDto createUser(UserRequestDto userRequestDto) {

        if (userRepository.findByUserName(userRequestDto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 이름입니다");
        }

        Set<Role> roles = new HashSet<>();
        roles.add(Role.ROLE_AUTHOR);

        if (userRequestDto.getUsername().equals("admin")) {
            roles.add(Role.ROLE_ADMIN);
        }

        return EntityDtoMapper.toDto(
                userRepository.save(
                        User.builder()
                                .userName(userRequestDto.getUsername())
                                .password(userRequestDto.getPassword())
                                .roles(roles)
                                .build()));
    }

    public UserResponseDto updateUser(
            MiniLongUserDeatils miniLongUserDeatils, Long userId, UserRequestDto userRequestDto) {
        if (!miniLongUserDeatils.getAuthorities().stream()
                        .anyMatch((auth) -> auth.getAuthority().equals(Role.ROLE_ADMIN.name()))
                && !miniLongUserDeatils.getUserId().equals(userId)) {
            throw new NotAuthorizedException("권한이 없습니다.");
        }

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new UserNotFoundException("해당 아이디를 가진 사용자를 찾을수 없습니다"));

        user.setUserName(userRequestDto.getUsername());
        user.setPassword(userRequestDto.getPassword());

        User updatedUser = userRepository.save(user);

        return EntityDtoMapper.toDto(updatedUser);
    }

    public void deleteUser(Long userId) {
        userRepository
                .findById(userId)
                .orElseThrow(() -> new UserNotFoundException("해당 아이드를 가진 사용자를 찾을수 없습니다"));
        userRepository.deleteById(userId);
    }

    public UserResponseDto getUserByUserName(String userName) {
        return userRepository
                .findByUserName(userName)
                .map(user -> EntityDtoMapper.toDto(user))
                .orElseThrow(() -> new UserNotFoundException("해당이름을 가진 사용자를 찾을수 없습니다"));
    }
}
