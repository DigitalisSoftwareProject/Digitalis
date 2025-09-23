package de.sopro.repository;

import de.sopro.model.UserNotification;
import org.springframework.data.repository.CrudRepository;
import de.sopro.model.UserNotification;
import java.util.List;

public interface NotificationboxRepository extends CrudRepository<UserNotification, Integer> {
    //List<Notification> findByUserUserId(Integer userId);

public interface NotificationboxRepository extends CrudRepository<UserNotification, Long> {
    // List<UserNotification> findByUserId(Long userID);
}
