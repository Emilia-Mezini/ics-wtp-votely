package oth.ics.wtp.votely.backend.repositories;

import org.springframework.data.repository.CrudRepository;
import oth.ics.wtp.votely.backend.entities.Question;

import java.util.List;

public interface QuestionRepository extends CrudRepository<Question,Long> {
    List<Question> findByPollId(long pollId);
}
