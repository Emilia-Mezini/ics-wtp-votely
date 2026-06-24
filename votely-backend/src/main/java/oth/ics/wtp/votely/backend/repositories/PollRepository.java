package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.Poll;
import java.util.List;
import java.util.Optional;

public interface PollRepository extends CrudRepository<Poll,Long>{
    Optional<Poll> findByTitle(String title);
    List<Poll> findByCreatorId(long creatorId);

}
