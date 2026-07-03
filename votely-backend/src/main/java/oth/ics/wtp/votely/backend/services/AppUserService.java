package oth.ics.wtp.votely.backend.services;

import jakarta.transaction.Transactional;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import oth.ics.wtp.votely.backend.errors.ClientErrors;
import oth.ics.wtp.votely.backend.dtos.AppUserDto;
import oth.ics.wtp.votely.backend.dtos.CreateAppUserDto;
import oth.ics.wtp.votely.backend.dtos.UserStatisticsDto;
import oth.ics.wtp.votely.backend.entities.AppUser;
import oth.ics.wtp.votely.backend.entities.ParticipationStatus;
import oth.ics.wtp.votely.backend.repositories.AppUserRepository;
import oth.ics.wtp.votely.backend.repositories.ParticipationRepository;
import oth.ics.wtp.votely.backend.repositories.PollRepository;
import oth.ics.wtp.votely.backend.entities.Poll;

import java.util.List;
import java.util.stream.StreamSupport;


@Service public class AppUserService implements UserDetailsService {
    private final AppUserRepository appUserRepo;
    private final PollRepository pollRepository;
    private final ParticipationRepository participationRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AppUserService(AppUserRepository appUserRepo, PollRepository pollRepository,
                          ParticipationRepository participationRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepo = appUserRepo;
        this.pollRepository = pollRepository;
        this.participationRepository = participationRepository;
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

    @Transactional
    public AppUserDto create(CreateAppUserDto createAppUser){
        if(appUserRepo.findByUsername(createAppUser.username()).isPresent()){
            throw ClientErrors.userNameTaken(createAppUser.username());
        }
        AppUser appUser = toEntity(createAppUser);
        appUserRepo.save(appUser);
        return toDto(appUser);
    }


    public AppUserDto get(String userName) {
        return appUserRepo.findByUsername(userName)
                .map(this::toDto)
                .orElseThrow(() -> ClientErrors.userNotFound(userName));
    }


    public AppUserDto getCurrentUser() {
        return toDto(getCurrentUserEntity());
    }


    public UserStatisticsDto getStatistics(AppUser user) {
        List<Poll> myPolls = pollRepository.findByCreatorId(user.getId());
        long pollsCreated = myPolls.size();
        long pollsFinished = myPolls.stream().filter(Poll::isFinished).count();
        long pollsParticipated = participationRepository
                .findByParticipationStatusAndUserId(ParticipationStatus.PARTICIPATED, user.getId())
                .size();
        long pendingInvitations = participationRepository
                .findByParticipationStatusAndUserId(ParticipationStatus.INVITED, user.getId())
                .size();
        return new UserStatisticsDto(pollsCreated, pollsParticipated, pollsFinished, pendingInvitations);
    }


    @Transactional
    public void deleteUser(String userName){
        AppUser appUser = appUserRepo.findByUsername(userName)
                .orElseThrow(() -> ClientErrors.userNotFound(userName));
        appUserRepo.delete(appUser);

    }


    public List<AppUserDto> list() {
        return StreamSupport.stream(appUserRepo.findAll().spliterator(), false).map(this::toDto).toList();
    }

    public AppUser getCurrentUserEntity() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw ClientErrors.unauthorized();
        }
        String userName = auth.getName();
        return appUserRepo.findByUsername(userName)
                .orElseThrow(() -> ClientErrors.userNotFound(userName));
    }

    private AppUserDto toDto(AppUser appUser){return new AppUserDto(appUser.getId(), appUser.getUsername(), appUser.getRoles());}


    private AppUser toEntity(CreateAppUserDto createAppUser){
        String encodedPassword = passwordEncoder.encode(createAppUser.password());
        return new AppUser(createAppUser.username(), encodedPassword, createAppUser.roles());
    }

}