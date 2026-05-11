package com.piyush.hospitalManagement.repo;

import com.piyush.hospitalManagement.model.User;
import com.piyush.hospitalManagement.model.type.AuthProviderType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByProviderIdAndProviderType(String providerId, AuthProviderType providerType);
}
