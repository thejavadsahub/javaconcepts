package demos.advice.advised;

//Author @dsa.java.hub

/** One error shape for the whole API, so every client can parse every error the same way. */
public record ErrorBody(int status, String error, String message) {
}
