package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.Answer;
import oth.ics.wtp.votely.backend.entities.Question;
import java.util.List;

public interface AnswerRepository extends CrudRepository<Question, Long> {
    List<Answer> findByQuestionId(long questionId);
    List<Answer> findByParticipationId(long participationId);
}
