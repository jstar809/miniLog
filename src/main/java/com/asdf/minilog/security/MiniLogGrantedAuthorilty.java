package com.asdf.minilog.security;

import com.asdf.minilog.entity.Role;
import org.springframework.security.core.GrantedAuthority;

public class MiniLogGrantedAuthorilty implements GrantedAuthority {

    private final Role role;

    public MiniLogGrantedAuthorilty(Role role) {
        this.role = role;
    }

    @Override
    public String getAuthority() {
        return role.name();
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        } else if (obj instanceof MiniLogGrantedAuthorilty) {
            return this.role.equals(((MiniLogGrantedAuthorilty) obj).role);
        } else {
            return false;
        }
    }

    public int hashCode() {

        return role.hashCode();
    }

    public String toString() {
        return this.role.name();
    }
}
