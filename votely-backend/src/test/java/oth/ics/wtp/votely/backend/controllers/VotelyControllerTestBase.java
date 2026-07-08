package oth.ics.wtp.votely.backend.controllers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import oth.ics.wtp.votely.backend.dtos.CreateAppUserDto;
import oth.ics.wtp.votely.backend.services.AppUserService;
import java.util.List;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public abstract class VotelyControllerTestBase {

    protected static final String USER = "USER";

    @Autowired
    private AppUserService appUserService;

    @BeforeEach
    public void beforeEach(){
        appUserService.create(new CreateAppUserDto("user1","ignored", List.of(USER)));
        appUserService.create(new CreateAppUserDto("user2","ignored", List.of(USER)));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    protected void authenticateAs(String username, String... roles) {
        UserDetails user = User.builder().username(username).password("ignored").roles(roles).build();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, user.getPassword(), user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    protected void authenticateAsUser1(){
        authenticateAs("user1",USER);
    }


    protected  void authenticateAsUser2(){
        authenticateAs("user2",USER);
    }

}
