package oth.ics.wtp.votely.backend.entities;
import jakarta.persistence.*;

@Entity
public class Answer {
    @Id @GeneratedValue
    private long id;
    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;
    @ManyToOne
    @JoinColumn(name = "participation_id")
    private Participation participation;
    private String textValue;
    private Boolean booleanValue;
    private Integer numericValue;

    public Answer(){}
    public Answer(Question question, Participation participation){
        this.question = question;
        this.participation = participation;
    }

    public long getId(){ return id;}
    public Question getQuestion(){return question;}
    public void setQuestion(Question question) { this.question = question; }
    public Participation getParticipation(){ return participation;}
    public void setParticipation(Participation participation) { this.participation = participation; }
    public String getTextValue(){ return textValue;}
    public void setTextValue(String textValue){ this.textValue=textValue;}
    public Boolean getBooleanValue(){ return booleanValue;}
    public void setBooleanValue(Boolean booleanValue){ this.booleanValue=booleanValue;}
    public Integer getNumericValue(){ return numericValue;}
    public void setNumericValue(Integer numericValue){ this.numericValue=numericValue;}

}
