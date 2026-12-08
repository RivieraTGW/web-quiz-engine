package engine.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import engine.dto.CompletionResponse;
import engine.dto.QuizRequest;
import engine.dto.QuizResponse;
import engine.dto.SolveRequest;
import engine.dto.SolveResponse;
import engine.service.QuizService;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping
    public ResponseEntity<QuizResponse> createQuiz(@Valid @RequestBody QuizRequest quizRequest, Authentication auth) {
        return ResponseEntity.ok(quizService.createQuiz(quizRequest, auth.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id, Authentication auth) {
        quizService.deleteQuiz(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizResponse> getQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuiz(id));
    }

    @GetMapping
    public ResponseEntity<Page<QuizResponse>> getAllQuizzes(@RequestParam(defaultValue = "0") @Min(0) int page) {
        return ResponseEntity.ok(quizService.getAllQuizzes(page));
    }

    @GetMapping("/completed")
    public ResponseEntity<Page<CompletionResponse>> getUserCompletedQuizzes(Authentication auth,
                                                                            @RequestParam(defaultValue = "0") @Min(0) int page) {
        return ResponseEntity.ok(quizService.getUserCompletedQuizzes(auth.getName(), page));
    }

    @PostMapping("/{id}/solve")
    public ResponseEntity<SolveResponse> solveQuiz(@PathVariable Long id,
                                                   @Valid @RequestBody SolveRequest solveRequest,
                                                   Authentication auth) {
        return ResponseEntity.ok(quizService.solveQuiz(id, solveRequest, auth.getName()));
    }
}
