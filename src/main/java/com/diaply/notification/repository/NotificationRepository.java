package com.diaply.notification.repository;

import com.diaply.notification.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {

  List<Notification> findByUserIdOrderByRegisterDateDesc(String userId, Pageable pageable);

  long countByUserIdAndReadYn(String userId, String readYn);

  @Modifying
  @Query("UPDATE Notification n SET n.readYn = 'Y' WHERE n.userId = :userId AND n.readYn = 'N'")
  int markAllAsRead(@Param("userId") String userId);
}
