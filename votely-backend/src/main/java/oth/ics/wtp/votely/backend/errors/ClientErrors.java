package oth.ics.wtp.votely.backend.errors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


public class ClientErrors {
    private static final Logger logger = LoggerFactory.getLogger(ClientErrors.class);

    public static ResponseStatusException unauthorized() {
        return log(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "valid Basic credentials required"));
    }

    public static ResponseStatusException userNameTaken(String name) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "user name already taken: " + name));
    }

    public static ResponseStatusException userNotFound(String name) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "user with name " + name));
    }

    public static ResponseStatusException userNotFoundById(long id) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "user with id " + id));
    }

    public static ResponseStatusException pollTitleTaken(String title){
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "poll title already taken: "+title));
    }

    public static ResponseStatusException pollNotFound(long id){
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "poll with id "+id));
    }

    public static ResponseStatusException forbiddenAction(String role) {
        return log(new ResponseStatusException(HttpStatus.FORBIDDEN, "missing role or unauthorized action: " + role));
    }
    private static ResponseStatusException log(ResponseStatusException e) {
        logger.error("{}\n{}", ExceptionUtils.getMessage(e), ExceptionUtils.getStackTrace(e));
        return e;
    }
}
