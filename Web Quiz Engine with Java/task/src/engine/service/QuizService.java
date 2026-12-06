package engine.service;

import java.util.List;

import engine.dto.QuizRequest;
import engine.dto.QuizResponse;
import engine.dto.SolveRequest;
import engine.dto.SolveResponse;

public interface QuizService {

    QuizResponse createQuiz(QuizRequest quizRequest, String email);
    void deleteQuiz(Long id, String email);
    QuizResponse getQuiz(Long id);
    List<QuizResponse> getAllQuizzes();
    SolveResponse solveQuiz(Long id, SolveRequest solveRequest);
}
