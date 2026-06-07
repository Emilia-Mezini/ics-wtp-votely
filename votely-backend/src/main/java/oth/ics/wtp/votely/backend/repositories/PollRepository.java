package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.Poll;
import java.util.List;
import java.util.Optional;

public interface PollRepository extends CrudRepository<Poll,Long>{

    boolean existsByTitle(String title);
    Optional<Poll> findByTitle(String title);
    Optional<Poll> findByCreatorIdAndId(long creatorId,long id);
    List<Poll> findByCreatorId(long creatorId);

}
