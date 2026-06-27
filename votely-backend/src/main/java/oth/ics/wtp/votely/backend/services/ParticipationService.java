package oth.ics.wtp.votely.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import oth.ics.wtp.votely.backend.dtos.*;
import oth.ics.wtp.votely.backend.entities.*;
import oth.ics.wtp.votely.backend.errors.ClientErrors;
import oth.ics.wtp.votely.backend.repositories.*;
import java.time.Instant;
import java.util.List;

@Service
public class ParticipationService {
    private final ParticipationRepository participationRepository;
    private final PollRepository pollRepository;
    private final AppUserRepository appUserRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    public ParticipationService(ParticipationRepository participationRepository, PollRepository pollRepository,AppUserRepository appUserRepository, QuestionRepository questionRepository,AnswerRepository answerRepository){
        this.participationRepository = participationRepository;
        this.pollRepository = pollRepository;
        this.appUserRepository = appUserRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
    }

    @Transactional
    public void inviteUser(long pollId, InviteUserDto inviteDto, AppUser creator){
        Poll poll = checkPollExists(pollId);
        verifyCreator(poll,creator);
        AppUser invitedUser = appUserRepository.findByUsername(inviteDto.username())
                .orElseThrow(() -> ClientErrors.userNotFound(inviteDto.username()));
        if (invitedUser.getId() == creator.getId()) {
            throw ClientErrors.forbiddenAction("SELF_INVITE");
        }
        checkIfInvited(pollId,invitedUser);
        Participation participation = new Participation();
        participation.setPoll(poll);
        participation.setUser(invitedUser);
        participation.setParticipationStatus(ParticipationStatus.INVITED);
        participationRepository.save(participation);
    }

    public List<PollDto> getPendingPolls(AppUser user) {
        List<Participation> participation = participationRepository
                .findByParticipationStatusAndUserId(ParticipationStatus.INVITED, user.getId());
        return participation.stream()
                .map(Participation::getPoll)
                .map(this::toPollDto)
                .sorted((p1, p2) -> p2.dueDate().compareTo(p1.dueDate()))
                .toList();
    }

    @Transactional
    public void submitPoll(long pollId, SubmitPollDto submitDto, AppUser user) {
        Poll poll = checkPollExists(pollId);
        if (poll.isFinished()) {
            throw ClientErrors.pollAlreadyFinished(pollId);
        }
        Participation participation = participationRepository
                .findByPollIdAndUserId(pollId, user.getId())
                .orElseThrow(() -> ClientErrors.notInvitedToPoll(pollId, user.getUsername()));
        checkIfParticipated(pollId,participation);

        submitDto.answers().forEach(answerDto -> {
            Question question = questionRepository.findById(answerDto.questionId())
                    .orElseThrow(() -> ClientErrors.questionNotFound(answerDto.questionId()));

            Answer answer = toAnswerEntity(answerDto, question, participation);
            answerRepository.save(answer);
        });
        participation.setParticipationStatus(ParticipationStatus.PARTICIPATED);
        participation.setSubmittedAt(Instant.now());

        participationRepository.save(participation);
    }

    @Transactional
    public List<ParticipantSubmissionDto> getIndividualResults(long pollId, AppUser creator) {
        Poll poll = checkPollExists(pollId);
        verifyCreator(poll, creator);
        if (!poll.isFinished()) {
            throw ClientErrors.pollNotFinished(pollId);
        }
        List<Participation> participation = participationRepository.findByPollIdAndParticipationStatus(pollId, ParticipationStatus.PARTICIPATED);
        return participation.stream()
                .map(this::toParticipantSubmissionDto)
                .toList();
    }

    public List<QuestionAggregateDto> getAggregateResults(long pollId, AppUser creator) {
        Poll poll = checkPollExists(pollId);
        verifyCreator(poll, creator);

        if (!poll.isFinished()) {
            throw ClientErrors.pollNotFinished(pollId);
        }
        List<Question> questions = questionRepository.findByPollId(pollId);

        return questions.stream()
                .map(this::calculateAggregate)
                .toList();
    }

    private PollDto toPollDto(Poll poll) {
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

    private QuestionDto toQuestionDto(Question question) {
        return new QuestionDto(
                question.getId(),
                question.getQuestionString(),
                question.getAnswerType()
        );
    }

    private ParticipantSubmissionDto toParticipantSubmissionDto(Participation participation) {
        return new ParticipantSubmissionDto(
                participation.getId(),
                participation.getUser().getUsername(),
                participation.getSubmittedAt(),
                participation.getAnswers().stream()
                        .map(this::toAnswerResultDto)
                        .toList()
        );
    }


    private AnswerResultDto toAnswerResultDto(Answer answer) {
        return new AnswerResultDto(
                answer.getQuestion().getId(),
                answer.getQuestion().getQuestionString(),
                answer.getQuestion().getAnswerType(),
                answer.getTextValue(),
                answer.getBooleanValue(),
                answer.getNumericValue()
        );
    }
    private Answer toAnswerEntity(AnswerInputDto dto, Question question, Participation participation) {
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setParticipation(participation);

        AnswerType type = question.getAnswerType();
        if (type == AnswerType.PLAIN_TEXT) {
            answer.setTextValue(dto.textValue());
        } else if (type == AnswerType.BOOLEAN) {
            answer.setBooleanValue(dto.booleanValue());
        } else if (type == AnswerType.NUMERIC) {
            answer.setNumericValue(dto.numericValue());
        }
        return answer;
    }

    private Poll checkPollExists(long pollId) {
        return pollRepository.findById(pollId)
                .orElseThrow(() -> ClientErrors.pollNotFound(pollId));
    }

    private void verifyCreator(Poll poll, AppUser user) {
        if (poll.getCreator().getId() != user.getId()) {
            throw ClientErrors.forbiddenAction("USER");
        }
    }

    private void checkIfInvited(long  pollId, AppUser invitedUser) {
        if (participationRepository.existsByPollIdAndUserId(pollId, invitedUser.getId())) {
            throw ClientErrors.userAlreadyInvited(invitedUser.getUsername());
        }
    }

    private void checkIfParticipated( long pollId,Participation participation){
        if (participation.getParticipationStatus() == ParticipationStatus.PARTICIPATED) {
            throw ClientErrors.alreadyParticipated(pollId);
        }
    }

    private QuestionAggregateDto calculateAggregate(Question question) {
        List<Answer> answers = answerRepository.findByQuestionId(question.getId());
        AnswerType type = question.getAnswerType();

        if (type == AnswerType.BOOLEAN) {
            return calculateBooleanAggregate(question, answers);
        } else if (type == AnswerType.NUMERIC) {
            return calculateNumericAggregate(question, answers);
        } else {
            return new QuestionAggregateDto(
                    question.getId(), question.getQuestionString(), type, null, null, null);
        }
    }

    private QuestionAggregateDto calculateBooleanAggregate(Question question, List<Answer> answers) {
        long yesCount = answers.stream()
                .filter(a -> Boolean.TRUE.equals(a.getBooleanValue()))
                .count();
        long noCount = answers.stream()
                .filter(a -> Boolean.FALSE.equals(a.getBooleanValue()))
                .count();

        return new QuestionAggregateDto(
                question.getId(), question.getQuestionString(), question.getAnswerType(),
                null, yesCount, noCount);
    }

    private QuestionAggregateDto calculateNumericAggregate(Question question, List<Answer> answers) {
        double average = answers.stream()
                .filter(a -> a.getNumericValue() != null)
                .mapToDouble(Answer::getNumericValue)
                .average()
                .orElse(0.0);

        return new QuestionAggregateDto(
                question.getId(), question.getQuestionString(), question.getAnswerType(),
                average, null, null);
    }
}
