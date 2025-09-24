package de.sopro.repository;

import de.sopro.model.GeneralUser;
import de.sopro.model.User;
import org.springframework.data.repository.CrudRepository;
import de.sopro.model.UserNotification;
import java.util.List;
import java.util.Optional;

public interface NotificationboxRepository extends CrudRepository<UserNotification, Long> {
    Optional<List<UserNotification>> findByGeneralUser(GeneralUser generalUser);

}
