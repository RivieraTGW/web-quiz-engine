package engine.service.impl;

import java.util.List;
import java.util.Set;
import jakarta.transaction.Transactional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import engine.dto.QuizRequest;
import engine.dto.QuizResponse;
import engine.dto.SolveRequest;
import engine.dto.SolveResponse;
import engine.exception.QuizAuthorMismatchException;
import engine.exception.QuizNotFoundException;
import engine.model.Quiz;
import engine.model.User;
import engine.repository.QuizRepository;
import engine.repository.UserRepository;
import engine.service.QuizService;

@Service
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    public QuizServiceImpl(QuizRepository quizRepository, UserRepository userRepository) {
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public QuizResponse createQuiz(QuizRequest quizRequest, String email) {
        User author = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));
        Quiz quiz = QuizRequest.toQuiz(quizRequest, author);
        return QuizResponse.from(quizRepository.save(quiz));
    }

    @Override
    @Transactional
    public void deleteQuiz(Long id, String email) {
        Quiz quiz = findQuiz(id);
        User author = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));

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
    public List<QuizResponse> getAllQuizzes() {
        return quizRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(QuizResponse::from)
                .toList();
    }

    @Override
    public SolveResponse solveQuiz(Long id, SolveRequest solveRequest) {
        Set<Integer> quizAnswerAsSet = Set.copyOf(findQuiz(id).getAnswer());
        Set<Integer> requestAnswerAsSet = Set.copyOf(solveRequest.answer());
        return quizAnswerAsSet.equals(requestAnswerAsSet) ? SolveResponse.correct() : SolveResponse.wrong();
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
    }
}
