package engine.exception;

public class QuizAuthorMismatchException extends RuntimeException {

    public QuizAuthorMismatchException(Long id) {
        super("Quiz " + id + " author mismatch");
    }
}
