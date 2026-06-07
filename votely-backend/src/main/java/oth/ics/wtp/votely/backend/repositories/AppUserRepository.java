package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.AppUser;
import java.util.Optional;

public interface AppUserRepository extends CrudRepository<AppUser,Long> {
    Optional<AppUser> findByUsername(String username);
}
