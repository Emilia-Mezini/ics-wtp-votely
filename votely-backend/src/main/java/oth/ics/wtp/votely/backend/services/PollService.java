package oth.ics.wtp.votely.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import oth.ics.wtp.votely.backend.dtos.*;
import oth.ics.wtp.votely.backend.entities.AppUser;
import oth.ics.wtp.votely.backend.entities.Poll;
import oth.ics.wtp.votely.backend.entities.Question;
import oth.ics.wtp.votely.backend.errors.ClientErrors;
import oth.ics.wtp.votely.backend.repositories.PollRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PollService {
    private final PollRepository pollRepository;

    public PollService(PollRepository pollRepository){
        this.pollRepository = pollRepository;
    }

    @Transactional
    public PollDto createPoll(CreatePollDto createPollDto, AppUser appUser){
        if(pollRepository.findByTitle(createPollDto.title()).isPresent()) {
            throw (ClientErrors.pollTitleTaken(createPollDto.title()));
        }
        Poll poll = toEntity(createPollDto,appUser);
        Poll savedPoll = pollRepository.save(poll);
        List<Question> questions = createPollDto.questions().stream()
                .map(q -> toEntity(q, savedPoll))
                .collect(Collectors.toCollection(ArrayList::new));
        savedPoll.setQuestions(questions);
        return toDto(pollRepository.save(savedPoll));
    }


    public PollDto get(long id) {
        return pollRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> ClientErrors.pollNotFound(id));
    }


    @Transactional
    public PollDto updatePoll(long pollId,UpdatePollDto updatePollDto,AppUser appUser){
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> ClientErrors.pollNotFound(pollId));
        if(poll.getCreator().getId()!= appUser.getId()){
            throw ClientErrors.forbiddenAction("USER");
        }
        if (!poll.getTitle().equals(updatePollDto.title())) {
            if (pollRepository.findByTitle(updatePollDto.title()).isPresent()) {
                throw ClientErrors.pollTitleTaken(updatePollDto.title());
            }
        }
        poll.setTitle(updatePollDto.title());
        poll.setDescription(updatePollDto.description());
        poll.setDueDate(updatePollDto.dueDate());

        return toDto(pollRepository.save(poll));
    }


    @Transactional
    public void deletePoll(long pollId, AppUser appUser){
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> ClientErrors.pollNotFound(pollId));
        if(poll.getCreator().getId()!= appUser.getId()){
            throw ClientErrors.forbiddenAction("USER");
        }
        pollRepository.delete(poll);
    }


    @Transactional
    public PollDto finishPoll(long pollId, AppUser appUser){
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(()-> ClientErrors.pollNotFound(pollId));
        if(poll.getCreator().getId()!= appUser.getId()){
            throw ClientErrors.forbiddenAction("USER");
        }
        poll.setFinished(true);
        return toDto(pollRepository.save(poll));
    }

    public List<PollDto> getPollsByCreator(AppUser creator){
        List<Poll> polls = pollRepository.findByCreatorId(creator.getId());
        return polls.stream()
                .map(this::toDto)
                .toList();
    }

    private PollDto toDto(Poll poll){
        return new PollDto(
                poll.getId(),
                poll.getTitle(),
                poll.getDescription(),
                poll.getDueDate(),
                poll.isFinished(),
                poll.getCreator().getUsername(),
                poll.getQuestions().stream()
                        .map(this::toQuestionDto)
                        .toList()
        );
    }

    private Poll toEntity(CreatePollDto createPollDto, AppUser creator){
        return new Poll(
                createPollDto.title(),
                createPollDto.dueDate(),
                creator,
                createPollDto.description());
    }

    private QuestionDto toQuestionDto(Question question) {
        return new QuestionDto(
                question.getId(),
                question.getQuestionString(),
                question.getAnswerType()
        );
    }

    private Question toEntity(CreateQuestionDto createQuestionDto, Poll poll) {
        Question question = new Question();
        question.setQuestionString(createQuestionDto.questionString());
        question.setAnswerType(createQuestionDto.answerType());
        question.setPoll(poll);
        return question;
    }

}

