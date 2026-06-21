package oth.ics.wtp.votely.backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;
import oth.ics.wtp.votely.backend.dtos.AppUserDto;
import oth.ics.wtp.votely.backend.dtos.CreateAppUserDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppUserControllerTest extends VotelyControllerTestBase {
    @Autowired private AppUserController userController;

    @BeforeEach
    @Override
    public void beforeEach() {
        super.beforeEach();
    }


    @Test public void testCreateList(){
        userController.createUser(new CreateAppUserDto("user13","12332", List.of(USER)));
        List<AppUserDto> users = userController.listUsers();

        assertTrue(users.stream().anyMatch(u -> u.username().equals("user13")
                && u.roles().contains(USER)));
        assertTrue(users.stream().anyMatch(u -> u.username().equals("user1")));
        assertTrue(users.stream().anyMatch(u -> u.username().equals("user2")));
    }

    @Test public void testUniqueName(){
        userController.createUser(new CreateAppUserDto("user13","12332",List.of(USER)));
        assertThrows(ResponseStatusException.class, () ->
                userController.createUser(new CreateAppUserDto("user13", "12332", List.of(USER))));
    }

    }


















