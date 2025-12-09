package com.example.Problem3.config;

import com.example.Problem3.models.UserInfo;

import com.example.Problem3.repository.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
@Service
public class UserInforUserDetailsService implements UserDetailsService {


    @Autowired
    private UserInfoRepository userRepo;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
       UserInfo user = userRepo.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("User not found"));
       return new UserinfoUserDetails(user);
    }
}
