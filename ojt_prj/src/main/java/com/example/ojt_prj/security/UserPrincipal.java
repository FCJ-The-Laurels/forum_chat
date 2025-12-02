package com.example.ojt_prj.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.security.Principal;
import java.util.Collection;
import java.util.Collections;

@Getter
public class UserPrincipal implements UserDetails, Principal {

    // ✅ SỬA LỖI: Đảm bảo có trường 'id' để lưu ID người dùng
    private final String id;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String id, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.authorities = authorities != null ? authorities : Collections.emptyList();
    }

    // Các phương thức khác của UserDetails có thể trả về giá trị mặc định
    // vì chúng ta đang dùng JWT và không quản lý tài khoản theo cách truyền thống.

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null; // Không cần mật khẩu
    }

    @Override
    public String getUsername() {
        return this.id; // Dùng ID làm username
    }

    // Principal interface method - required by java.security.Principal
    @Override
    public String getName() {
        return this.id; // Return ID as name for Principal interface
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
