package oth.ics.wtp.votely.backend.controllers;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.votely.backend.dtos.AppUserDto;
import oth.ics.wtp.votely.backend.dtos.CreateAppUserDto;
import oth.ics.wtp.votely.backend.dtos.UserStatisticsDto;
import oth.ics.wtp.votely.backend.entities.AppUser;
import oth.ics.wtp.votely.backend.services.AppUserService;
import java.util.List;

@EnableMethodSecurity
@CrossOrigin
@RestController
public class AppUserController {
    private final AppUserService userService;

    @Autowired
    public AppUserController(AppUserService userService){
        this.userService = userService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "users", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public AppUserDto createUser(@RequestBody CreateAppUserDto createAppUser) {
        return userService.create(createAppUser);
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "users/current", produces = MediaType.APPLICATION_JSON_VALUE)
    public AppUserDto getCurrentUser() {
        return userService.getCurrentUser();
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "users/me/statistics", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserStatisticsDto getMyStatistics() {
        AppUser user = userService.getCurrentUserEntity();
        return userService.getStatistics(user);
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value="users/{userName}", produces = MediaType.APPLICATION_JSON_VALUE)
    public AppUserDto getUser(@PathVariable String userName) {
        return userService.get(userName);
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "users", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AppUserDto> listUsers() {
        return userService.list();
    }

    @SecurityRequirement(name = "basicAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "users/{username}")
    public void deleteUser(@PathVariable String username) {
        userService.deleteUser(username);
    }
}