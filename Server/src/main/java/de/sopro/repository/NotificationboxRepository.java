package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;

public interface NotificationboxRepository extends CrudRepository<Notification, Long> {
    List<Notification> findByUserId(Long userID);
}
