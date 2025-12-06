package com.example.Problem3.config;

import com.example.Problem3.models.UserInfo;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserinfoUserDetails implements UserDetails {

    private UserInfo userInfo;

    public UserInfo getUserInfo(){
        return userInfo;
    }

    private String name;
    private String password;
    List<GrantedAuthority> authorities;

    public UserinfoUserDetails(UserInfo userInfo){

    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

    @Override
    public String getPassword() {
        return userInfo.getPassword();
    }

    @Override
    public String getUsername() {
        return userInfo.getUserName();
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
