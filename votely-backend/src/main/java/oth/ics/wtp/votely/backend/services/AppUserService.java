package oth.ics.wtp.votely.backend.services;

import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import oth.ics.wtp.votely.backend.entities.AppUser;
import oth.ics.wtp.votely.backend.repositories.AppUserRepository;

@Service public class AppUserService implements UserDetailsService {
    private final AppUserRepository appUserRepo;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository appUserRepo, PasswordEncoder passwordEncoder) {
        this.appUserRepo = appUserRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        AppUser user = appUserRepo.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException(userName));

        return User.builder()
                .username(user.getUsername())
                .password(user.getEncodedPassword())
                .roles(user.getRoles().toArray(new String[0]))
                .build();
    }
}


