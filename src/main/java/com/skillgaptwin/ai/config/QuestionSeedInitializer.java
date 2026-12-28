package com.skillgaptwin.ai.config;

import com.skillgaptwin.ai.entity.AssessmentQuestion;
import com.skillgaptwin.ai.entity.InterviewQuestion;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.enums.InterviewDifficulty;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import com.skillgaptwin.ai.repository.AssessmentQuestionRepository;
import com.skillgaptwin.ai.repository.InterviewQuestionRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds curated sample MCQ and interview questions idempotently.
 * Runs after SeedDataInitializer.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class QuestionSeedInitializer implements ApplicationRunner {

    private final SkillRepository skillRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final InterviewQuestionRepository interviewQuestionRepository;

    public QuestionSeedInitializer(SkillRepository skillRepository,
                                   AssessmentQuestionRepository assessmentQuestionRepository,
                                   InterviewQuestionRepository interviewQuestionRepository) {
        this.skillRepository = skillRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.interviewQuestionRepository = interviewQuestionRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (assessmentQuestionRepository.count() == 0) {
            seedMcq("core java", "Which keyword prevents a Java class from being subclassed?",
                    "static", "final", "abstract", "volatile", "B",
                    "A final class cannot be extended in Java.", SkillDifficulty.BEGINNER);
            seedMcq("core java", "Which collection guarantees unique elements without duplicates?",
                    "ArrayList", "LinkedList", "HashSet", "PriorityQueue", "C",
                    "HashSet implements Set and rejects duplicate elements.", SkillDifficulty.INTERMEDIATE);
            seedMcq("sql", "Which SQL clause filters grouped aggregate results?",
                    "WHERE", "HAVING", "ORDER BY", "DISTINCT", "B",
                    "HAVING filters groups after GROUP BY aggregation.", SkillDifficulty.INTERMEDIATE);
            seedMcq("spring boot", "Which annotation combines @Controller and @ResponseBody?",
                    "@Component", "@Service", "@RestController", "@Repository", "C",
                    "@RestController writes return values directly as HTTP response bodies.", SkillDifficulty.BEGINNER);
            seedMcq("html5", "Which HTML5 tag represents the dominant primary content of a document?",
                    "<section>", "<main>", "<aside>", "<div>", "B",
                    "<main> wraps the unique central content of the page.", SkillDifficulty.BEGINNER);
            seedMcq("javascript", "Which statement accurately describes const in ES6?",
                    "Creates immutable arrays", "Prevents reassignment of the variable binding", "Hoists with undefined", "Only works globally", "B",
                    "const blocks reassignment of the binding while allowing object mutation.", SkillDifficulty.INTERMEDIATE);
        }

        if (interviewQuestionRepository.count() == 0) {
            seedInterview("core java", "Explain the difference between HashMap and ConcurrentHashMap in Java.",
                    "thread-safe synchronization bucket lock null key performance", InterviewDifficulty.MEDIUM);
            seedInterview("sql", "What is the difference between INNER JOIN and LEFT JOIN in SQL?",
                    "matching rows unmatched null left table right table", InterviewDifficulty.EASY);
            seedInterview("spring boot", "How does JWT stateless authentication work in Spring Security?",
                    "token header bearer signature stateless filter securitycontext expiration", InterviewDifficulty.MEDIUM);
            seedInterview("javascript", "Explain async/await and how it handles Promises in JavaScript.",
                    "promise asynchronous non-blocking try catch resolve reject", InterviewDifficulty.EASY);
            seedInterview("communication skills", "Tell me about a technical challenge you solved in a project.",
                    "problem approach solution testing result teamwork", InterviewDifficulty.EASY);
        }
    }

    private void seedMcq(String normalizedSkill, String q, String a, String b, String c, String d,
                         String correct, String explanation, SkillDifficulty diff) {
        skillRepository.findByNormalizedName(normalizedSkill).ifPresent(skill ->
                assessmentQuestionRepository.save(
                        new AssessmentQuestion(skill, q, a, b, c, d, correct, explanation, diff)));
    }

    private void seedInterview(String normalizedSkill, String q, String expectedKeywords,
                               InterviewDifficulty diff) {
        skillRepository.findByNormalizedName(normalizedSkill).ifPresent(skill -> {
            InterviewQuestion iq = new InterviewQuestion();
            iq.setSkill(skill);
            iq.setQuestionText(q);
            iq.setExpectedAnswer(expectedKeywords);
            iq.setDifficultyLevel(diff);
            iq.setActive(true);
            interviewQuestionRepository.save(iq);
        });
    }
}
