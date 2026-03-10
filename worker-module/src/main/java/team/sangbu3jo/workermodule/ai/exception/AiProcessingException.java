package team.sangbu3jo.workermodule.ai.exception;

public class AiProcessingException extends RuntimeException {
    public AiProcessingException(String message) {
        super(message);
    }

    public AiProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}