package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.Answer;
import java.util.List;

public interface AnswerRepository extends CrudRepository<Answer, Long> {
    List<Answer> findByQuestionId(long questionId);
    List<Answer> findByParticipationId(long participationId);
}
