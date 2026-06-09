package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateAppUserDto(@NotEmpty String username, @NotEmpty String password,@NotEmpty List<String> roles){}

