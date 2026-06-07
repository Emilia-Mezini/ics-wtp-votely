package oth.ics.wtp.votely.backend.dtos;

import java.util.List;

public record AppUserDto(long id, String username,List<String> roles) {}

