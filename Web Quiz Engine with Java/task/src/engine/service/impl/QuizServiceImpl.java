package engine.service.impl;

import java.time.Instant;
import java.util.Set;
import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import engine.dto.CompletionResponse;
import engine.dto.QuizRequest;
import engine.dto.QuizResponse;
import engine.dto.SolveRequest;
import engine.dto.SolveResponse;
import engine.exception.QuizAuthorMismatchException;
import engine.exception.QuizNotFoundException;
import engine.model.Completion;
import engine.model.Quiz;
import engine.model.User;
import engine.repository.CompletionRepository;
import engine.repository.QuizRepository;
import engine.repository.UserRepository;
import engine.service.QuizService;

@Service
public class QuizServiceImpl implements QuizService {

    private static final int PAGE_SIZE = 10;

    private final QuizRepository quizRepository;
    private final CompletionRepository completionRepository;
    private final UserRepository userRepository;

    public QuizServiceImpl(QuizRepository quizRepository, CompletionRepository completionRepository, UserRepository userRepository) {
        this.quizRepository = quizRepository;
        this.completionRepository = completionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public QuizResponse createQuiz(QuizRequest quizRequest, String userEmail) {
        User author = findCurrentUser(userEmail);
        Quiz quiz = QuizRequest.toQuiz(quizRequest, author);
        return QuizResponse.from(quizRepository.save(quiz));
    }

    @Override
    @Transactional
    public void deleteQuiz(Long id, String userEmail) {
        Quiz quiz = findQuiz(id);
        User author = findCurrentUser(userEmail);

        if (quiz.getAuthor().getId().equals(author.getId())) {
            quizRepository.delete(quiz);
        } else {
            throw new QuizAuthorMismatchException(id);
        }
    }

    @Override
    public QuizResponse getQuiz(Long id) {
        return QuizResponse.from(findQuiz(id));
    }

    @Override
    public Page<QuizResponse> getAllQuizzes(int page) {
        return quizRepository
            .findAll(PageRequest.of(page, PAGE_SIZE, Sort.by(Sort.Direction.ASC, "id")))
            .map(QuizResponse::from);
    }

    @Override
    @Transactional
    public Page<CompletionResponse> getUserCompletedQuizzes(String userEmail, int page) {
        return completionRepository
            .findByUserEmail(userEmail, PageRequest.of(page, PAGE_SIZE,
                Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("id"))))
            .map(CompletionResponse::from);
    }

    @Override
    @Transactional
    public SolveResponse solveQuiz(Long id, SolveRequest solveRequest, String userEmail) {
        Quiz quiz = findQuiz(id);
        boolean correct = Set.copyOf(quiz.getAnswer()).equals(Set.copyOf(solveRequest.answer()));

        if (correct) {
            completionRepository.save(new Completion(findCurrentUser(userEmail), quiz, Instant.now()));
        }

        return correct ? SolveResponse.correct() : SolveResponse.wrong();
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
    }

    private User findCurrentUser(String userEmail) {
        return userRepository
                .findByEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));
    }
}
