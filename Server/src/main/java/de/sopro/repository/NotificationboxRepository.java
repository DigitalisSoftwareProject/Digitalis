package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;
import de.sopro.model.Notification;
import java.util.List;

public interface NotificationboxRepository extends CrudRepository<Notification, Integer> {
    //List<Notification> findByUserUserId(Integer userId);

}
