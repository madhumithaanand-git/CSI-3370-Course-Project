package com.campus.equipment.repository;

import com.campus.equipment.model.User;
import java.util.Optional;

public interface IUserRepository {
    Optional<User> findById(Long userId);
}
