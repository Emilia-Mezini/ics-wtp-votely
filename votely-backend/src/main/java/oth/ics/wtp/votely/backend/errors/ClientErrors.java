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

    public static ResponseStatusException userAlreadyInvited(String username) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already invited: " + username));
    }

    public static ResponseStatusException notInvitedToPoll(long pollId, String username){
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "User "+ username +" not invited to poll with id: "+pollId));
    }

    public static  ResponseStatusException alreadyParticipated(long pollId){
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST,"User already participated to poll with id: "+pollId));
    }

    public static ResponseStatusException pollAlreadyFinished(long pollId){
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Poll already finished: "+pollId));
    }

    public static ResponseStatusException questionNotFound(long questionId){
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND,"question with id: "+questionId));
    }

    public static ResponseStatusException pollNotFinished(long pollId){
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Poll not finished: "+pollId));
    }

    private static ResponseStatusException log(ResponseStatusException e) {
        logger.error("{}\n{}", ExceptionUtils.getMessage(e), ExceptionUtils.getStackTrace(e));
        return e;
    }


}
