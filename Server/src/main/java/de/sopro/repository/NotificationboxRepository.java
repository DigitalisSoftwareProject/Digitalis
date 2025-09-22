package de.sopro.repository;

import de.sopro.model.Notification;
import org.springframework.data.repository.CrudRepository;
import de.sopro.model.Notification;
import java.util.List;

import java.util.List;

public interface NotificationboxRepository extends CrudRepository<Notification, Long> {
    //List<Notification> findByUserId(Long userID);
}
