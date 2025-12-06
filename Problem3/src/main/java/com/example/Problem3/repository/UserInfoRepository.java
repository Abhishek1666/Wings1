package com.example.Problem3.repository;


import com.example.Problem3.models.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserInfoRepository extends JpaRepository<UserInfo, Integer> {


    Optional<UserInfo> findByUsername(String username);
}
