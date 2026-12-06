package com.brainrot.backend.repository;

import com.brainrot.backend.model.User;
import com.brainrot.backend.model.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {
        List<UserActivity> findByUserOrderByPlayedAtDesc(User user);
    }


