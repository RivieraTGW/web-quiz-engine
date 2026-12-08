package engine.dto;

import java.time.Instant;

import engine.model.Completion;

/**
 * A quiz completion as exposed by {@code GET /api/quizzes/completed}.
 *
 * <p>{@code id} identifies the quiz that was completed, not the completion
 * row. The same quiz can therefore appear more than once, with different
 * {@code completedAt} values.
 *
 * @param id          the completed quiz's id, not the completion row's id
 * @param completedAt the instant at which the quiz was solved correctly
 */
public record CompletionResponse(Long id, Instant completedAt) {

    public static CompletionResponse from(Completion completion) {
        return new CompletionResponse(completion.getQuiz().getId(), completion.getCompletedAt());
    }
}
