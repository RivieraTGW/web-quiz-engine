package engine.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(QuizNotFoundException.class)
    public ResponseEntity<Void> handleQuizNotFoundException(QuizNotFoundException e) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(EmailAlreadyUsedException.class)
    public ResponseEntity<Void> handleEmailAlreadyUsedException(EmailAlreadyUsedException e) {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(QuizAuthorMismatchException.class)
    public ResponseEntity<Void> handleQuizAuthorMismatchException(QuizAuthorMismatchException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
