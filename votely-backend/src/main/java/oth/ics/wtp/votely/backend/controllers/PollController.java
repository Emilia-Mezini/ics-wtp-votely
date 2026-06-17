package oth.ics.wtp.votely.backend.controllers;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.votely.backend.dtos.CreatePollDto;
import oth.ics.wtp.votely.backend.dtos.PollDto;
import oth.ics.wtp.votely.backend.dtos.UpdatePollDto;
import oth.ics.wtp.votely.backend.entities.AppUser;
import oth.ics.wtp.votely.backend.services.AppUserService;
import oth.ics.wtp.votely.backend.services.PollService;
import java.util.List;

@EnableMethodSecurity
@CrossOrigin
@RestController
@SecurityRequirement(name = "basicAuth")
public class PollController {
    private final AppUserService userService;
    private final PollService pollService;

    @Autowired
    public PollController( AppUserService userService, PollService pollService){
        this.userService = userService;
        this.pollService = pollService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "polls", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public PollDto createPoll(@RequestBody CreatePollDto createPollDto){
        AppUser user = userService.getCurrentUserEntity();
        return pollService.createPoll(createPollDto,user);
    }

    @GetMapping(value = "polls", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PollDto> getMyPolls() {
        AppUser user = userService.getCurrentUserEntity();
        return pollService.getPollsByCreator(user);
    }

    @GetMapping(value = "polls/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public PollDto getPoll(@PathVariable long id){
        return pollService.get(id);
    }

    @PutMapping(value =  "polls/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public PollDto updatePoll(@PathVariable long id, @RequestBody UpdatePollDto updatePollDto){
        AppUser user = userService.getCurrentUserEntity();
        return pollService.updatePoll(id, updatePollDto,user);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "polls/{id}")
    public void deletePoll(@PathVariable long id) {
        AppUser user = userService.getCurrentUserEntity();
        pollService.deletePoll(id, user);
    }

    @PutMapping(value = "polls/{id}/finish",produces = MediaType.APPLICATION_JSON_VALUE)
    public PollDto finishPoll(@PathVariable long id){
        AppUser user = userService.getCurrentUserEntity();
        return pollService.finishPoll(id, user);
    }

}
