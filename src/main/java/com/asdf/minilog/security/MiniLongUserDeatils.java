package com.asdf.minilog.security;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MiniLongUserDeatils implements UserDetails {
    private Long userId;
    private String username;
    private String password;
    private List<? extends GrantedAuthority> authorities;
}
