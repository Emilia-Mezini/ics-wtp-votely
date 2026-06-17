package oth.ics.wtp.votely.backend.controllers;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.votely.backend.dtos.*;
import oth.ics.wtp.votely.backend.entities.AppUser;
import oth.ics.wtp.votely.backend.services.AppUserService;
import oth.ics.wtp.votely.backend.services.ParticipationService;

import java.util.List;

@EnableMethodSecurity
@CrossOrigin
@RestController
@SecurityRequirement(name = "basicAuth")

public class ParticipationController {
    private final ParticipationService participationService;
    private final AppUserService userService;

    @Autowired
    public ParticipationController(ParticipationService participationService,AppUserService userService){
        this.participationService = participationService;
        this.userService = userService;
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping(value = "polls/{id}/invite",consumes = MediaType.APPLICATION_JSON_VALUE)
    public void inviteUser(@RequestBody InviteUserDto inviteUserDto,@PathVariable long id){
        AppUser user = userService.getCurrentUserEntity();
        participationService.inviteUser(id,inviteUserDto,user);
    }

    @GetMapping(value = "polls/pending", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PollDto> getPendingPolls() {
        AppUser user = userService.getCurrentUserEntity();
        return participationService.getPendingPolls(user);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping(value = "polls/{id}/submit",consumes = MediaType.APPLICATION_JSON_VALUE )
    public void submitPoll(@PathVariable long id,@RequestBody SubmitPollDto submitPollDto){
        AppUser user = userService.getCurrentUserEntity();
        participationService.submitPoll(id,submitPollDto,user);
    }

    @GetMapping(value = "polls/{id}/results/individual",produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ParticipantSubmissionDto> getIndividualResults(@PathVariable long id){
        AppUser user = userService.getCurrentUserEntity();
        return participationService.getIndividualResults(id,user);
    }

    @GetMapping(value = "polls/{id}/results/aggregate", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<QuestionAggregateDto> getAggregateResults(@PathVariable long id){
        AppUser user = userService.getCurrentUserEntity();
        return participationService.getAggregateResults(id,user);
    }

}
