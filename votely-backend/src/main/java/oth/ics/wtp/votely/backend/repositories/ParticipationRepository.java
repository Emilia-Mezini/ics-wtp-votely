package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.Participation;
import oth.ics.wtp.votely.backend.entities.ParticipationStatus;
import java.util.List;
import java.util.Optional;

public interface ParticipationRepository extends CrudRepository<Participation,Long> {
    List<Participation> findByParticipationStatusAndUserId(ParticipationStatus status, long userId);
    List<Participation> findByPollIdAndParticipationStatus(ParticipationStatus status, long pollId);
    Optional<Participation> findByPollIdAndUserId(long pollId,long userId);
    List<Participation> findByPollId(long pollId);
    boolean existsByPollIdAndUserId(long pollId, long userId);
}
