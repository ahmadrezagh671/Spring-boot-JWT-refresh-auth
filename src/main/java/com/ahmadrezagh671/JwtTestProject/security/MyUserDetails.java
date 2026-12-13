package com.ahmadrezagh671.JwtTestProject.security;

import com.ahmadrezagh671.JwtTestProject.models.MyUser;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class MyUserDetails implements UserDetails {

    private MyUser user;
    private String sessionRef;

    public MyUserDetails(MyUser user) {
        this.user = user;
    }

    public MyUserDetails(MyUser user, String sessionRef) {
        this.user = user;
        this.sessionRef = sessionRef;
    }

    public String getId() {
        return user.getId().toHexString();
    }

    public String getSessionRef() {
        return sessionRef;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority(user.getRole().toString()));
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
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
