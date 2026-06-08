package com.asdf.minilog.security;

import com.asdf.minilog.entity.User;
import com.asdf.minilog.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MiniLogUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    public MiniLogUserDetailService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user =
                userRepository
                        .findByUserName(username)
                        .orElseThrow(
                                () ->
                                        new UsernameNotFoundException(
                                                "user not found userName : " + username));
        List<GrantedAuthority> authoritiesList =
                user.getRoles().stream()
                        .map((role) -> new MiniLogGrantedAuthorilty(role))
                        .collect(Collectors.toList());

        return new MiniLongUserDeatils(
                user.getId(), user.getUserName(), user.getPassword(), authoritiesList);
    }
}
