package demos.advice.advised;

//Author @dsa.java.hub
import demos.advice.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * ONE class that turns exceptions from ALL controllers in this package into consistent JSON errors.
 * The most specific handler wins, and the last one is the safety net for everything unexpected.
 */
@RestControllerAdvice(basePackages = "demos.advice.advised")
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorBody> notFound(NotFoundException e) {
        return respond(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class})        // NumberFormatException is an IllegalArgumentException too
    public ResponseEntity<ErrorBody> badRequest(IllegalArgumentException e) {
        return respond(HttpStatus.BAD_REQUEST, "invalid request: " + e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> unexpected(Exception e) {
        // Log the real cause on the server here. The client only gets a generic message, never internal details.
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "something went wrong");
    }

    private ResponseEntity<ErrorBody> respond(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorBody(status.value(), status.getReasonPhrase(), message));
    }
}
