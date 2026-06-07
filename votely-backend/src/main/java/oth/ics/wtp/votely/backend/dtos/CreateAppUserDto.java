package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;

public record CreateAppUserDto(@NotEmpty String username, @NotEmpty String password){}

