package engine.service;

import org.springframework.data.domain.Page;

import engine.dto.CompletionResponse;
import engine.dto.QuizRequest;
import engine.dto.QuizResponse;
import engine.dto.SolveRequest;
import engine.dto.SolveResponse;

public interface QuizService {

    QuizResponse createQuiz(QuizRequest quizRequest, String userEmail);
    void deleteQuiz(Long id, String userEmail);
    QuizResponse getQuiz(Long id);
    Page<QuizResponse> getAllQuizzes(int page);
    Page<CompletionResponse> getUserCompletedQuizzes(String userEmail, int page);
    SolveResponse solveQuiz(Long id, SolveRequest solveRequest, String userEmail);
}
