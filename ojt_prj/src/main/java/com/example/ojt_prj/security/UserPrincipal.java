package com.example.ojt_prj.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@Getter
public class UserPrincipal {

    private final String id;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String id, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.authorities = authorities;
    }
}
