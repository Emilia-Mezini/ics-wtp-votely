package oth.ics.wtp.votely.backend.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
public class Question {
    @Id @GeneratedValue
    private long id;
    private String questionString;
    @ManyToOne @JoinColumn(name = "poll_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Poll poll;
    @Enumerated(EnumType.STRING)
    private AnswerType answerType;

    public Question(){}
    public Question(String questionString,Poll poll,AnswerType answerType){
        this.questionString = questionString;
        this.answerType = answerType;
        this.poll = poll;
    }

    public long getId(){ return id;}
    public String getQuestionString(){ return questionString;}
    public void setQuestionString(String questionString) {
        this.questionString = questionString;
    }
    public Poll getPoll() { return poll;}
    public void setPoll(Poll poll) { this.poll = poll; }
    public AnswerType getAnswerType(){ return answerType;}
    public void setAnswerType(AnswerType answerType){
        this.answerType = answerType;
    }
}
