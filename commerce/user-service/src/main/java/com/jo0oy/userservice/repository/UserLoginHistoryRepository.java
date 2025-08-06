package com.jo0oy.userservice.repository;

import com.jo0oy.userservice.domain.User;
import com.jo0oy.userservice.domain.UserLoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserLoginHistoryRepository extends JpaRepository<UserLoginHistory, Long> {
    List<UserLoginHistory> findByUserOrderByLoginTimeDesc(User user);
}
