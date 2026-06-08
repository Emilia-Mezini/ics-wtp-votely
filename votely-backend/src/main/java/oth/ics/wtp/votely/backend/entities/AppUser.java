package oth.ics.wtp.votely.backend.entities;

import jakarta.persistence.*;
import java.util.List;
import static jakarta.persistence.FetchType.EAGER;


@Entity
public class AppUser {
    @Id @GeneratedValue private long id;
    @Column(unique = true) private String username;
    private String password;
    @ElementCollection(fetch = EAGER) @CollectionTable private List<String> roles;

    public AppUser(){};

    public AppUser(String username,String password,List<String>roles){
        this.username=username;
        this.password=password;
        this.roles=roles;
    }

    public long getId() {
        return id;
    }

    public String getEncodedPassword(){
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername(){
        return username;
    }

    public void setUsername(String username){
        this.username=username;
    }

    public List<String> getRoles(){
        return roles;
    }

    public void setRoles(List<String> roles){
        this.roles=roles;
    }
}
