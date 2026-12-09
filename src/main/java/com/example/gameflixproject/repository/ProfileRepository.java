package com.example.gameflixproject.repository;

import com.example.gameflixproject.entity.Profile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    List<Profile> findByUserIdOrderByIdAsc(Long userId);
    Optional<Profile> findByIdAndUserId(Long id, Long userId);
}
