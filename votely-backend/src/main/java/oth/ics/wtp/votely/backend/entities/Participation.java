package oth.ics.wtp.votely.backend.entities;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.Instant;
import java.util.List;
import static oth.ics.wtp.votely.backend.entities.ParticipationStatus.INVITED;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "poll_id"}))
public class Participation {
    @Id @GeneratedValue private long id;
    @Enumerated(EnumType.STRING)
    private ParticipationStatus participationStatus;
    @ManyToOne @JoinColumn(name = "user_id") @OnDelete(action = OnDeleteAction.CASCADE)
    private AppUser user;
    @ManyToOne @JoinColumn(name = "poll_id") @OnDelete(action = OnDeleteAction.CASCADE)
    private Poll poll;
    @OneToMany(mappedBy = "participation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers;
    private Instant submittedAt;

    public Participation(){}
    public Participation(AppUser user,Poll poll){
        this.user = user;
        this.poll = poll;
        this.participationStatus = INVITED;
    }

    public long getId(){return id;}
    public AppUser getUser(){return user;}
    public void setUser(AppUser user){this.user=user;}
    public Poll getPoll(){return poll;}
    public void setPoll(Poll poll){this.poll=poll;}
    public List<Answer> getAnswers(){return answers;}
    public void setAnswers(List<Answer> answers) { this.answers = answers; }
    public Instant getSubmittedAt(){return submittedAt;}
    public void setSubmittedAt(Instant submittedAt){this.submittedAt=submittedAt;}
    public ParticipationStatus getParticipationStatus() { return participationStatus; }
    public void setParticipationStatus(ParticipationStatus participationStatus) {
        this.participationStatus = participationStatus; }

}
