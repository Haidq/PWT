package com.qizhi.pwt.notification;

import com.qizhi.pwt.notification.model.FcmToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {

    Optional<FcmToken> findByToken(String token);

    @EntityGraph(attributePaths = {"user"})
    List<FcmToken> findByUserId(Long userId);
}
