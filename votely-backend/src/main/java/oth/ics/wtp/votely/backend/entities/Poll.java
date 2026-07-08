package oth.ics.wtp.votely.backend.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static jakarta.persistence.FetchType.EAGER;

@Entity
public class Poll {
    @Id @GeneratedValue
    private long id;
    @Column(unique = true, nullable = false)
    private String title;
    private String description;
    private Instant dueDate;
    private boolean finished;
    @ManyToOne @JoinColumn(name = "creator_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private AppUser creator;
    @OneToMany(mappedBy = "poll", fetch = EAGER, cascade = CascadeType.ALL)
    private List<Question> questions;
    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL)
    private List<Participation> participations;

    public Poll(){}

    public Poll(String title,Instant dueDate,AppUser creator,String description){
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.creator = creator;
        this.finished = false;
    }

    public long getId(){ return id;}
    public String getTitle(){ return title;}
    public void setTitle(String title){ this.title = title;}
    public String getDescription(){ return description;}
    public void setDescription(String description){ this.description = description;}
    public Instant getDueDate(){ return dueDate;}
    public void setDueDate(Instant dueDate){ this.dueDate=dueDate;}
    public AppUser getCreator(){ return creator; }
    public List<Participation> getParticipations(){return participations;}
    public List<Question> getQuestions(){ return questions;}
    public void setQuestions(List<Question> questions){
        this.questions = questions;
    }
    public boolean isFinished(){return finished;}
    public void setFinished(boolean finished){this.finished=finished;}

}
