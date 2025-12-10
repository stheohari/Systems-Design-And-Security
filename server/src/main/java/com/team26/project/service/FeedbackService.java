package com.team26.project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Feedback;
import com.team26.project.domain.User;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.FeedbackRepository;
import com.team26.project.repository.UserRepository;

/**
 * Service class responsible for managing {@link Feedback} entities.
 * <p>
 * This service provides the core logic for:
 * - Creating feedback linked to assessments and users
 * - Retrieving feedback entries individually or by assessment
 * - Updating feedback content and type
 * - Deleting feedback entries
 * <p>
 * The service ensures that referenced assessments and users exist before
 * feedback is created, and timestamps are generated automatically.
 */
@Service
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;

    /**
     * Constructs a new {@code FeedbackService} with the required repositories.
     *
     * @param feedbackRepository repository for managing {@link Feedback} entities
     * @param assessmentRepository repository for retrieving assessments
     * @param userRepository repository for retrieving users
     */
    public FeedbackService(FeedbackRepository feedbackRepository,
                           AssessmentRepository assessmentRepository,
                           UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.assessmentRepository = assessmentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all feedback entries in the system.
     *
     * @return list of all {@link Feedback} records
     */
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    /**
     * Retrieves a single feedback entry by its ID.
     *
     * @param id the feedback ID
     * @return the matching {@link Feedback}
     * @throws IllegalArgumentException if no feedback exists with the given ID
     */
    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback not found with id: " + id));
    }

    /**
     * Retrieves all feedback entries associated with a specific assessment.
     *
     * @param assessmentId the ID of the assessment
     * @return list of feedback entries linked to the assessment
     * @throws IllegalArgumentException if the assessment does not exist
     */
    public List<Feedback> getFeedbackForAssessment(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Assessment not found with id: " + assessmentId));
        return feedbackRepository.findByAssessment(assessment);
    }

    /**
     * Creates a new feedback entry associated with an assessment and user.
     * <p>
     * The method ensures both the assessment and user exist before creating
     * the record, and assigns a timestamp automatically.
     *
     * @param assessmentId ID of the associated assessment
     * @param userId ID of the user creating the feedback
     * @param content textual feedback content
     * @param feedbackType classification of feedback (e.g. INTERNAL / EXTERNAL)
     * @return the saved {@link Feedback} entity
     * @throws IllegalArgumentException if the assessment or user does not exist
     */
    public Feedback createFeedback(Long assessmentId, Long userId, String content, String feedbackType) {

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Feedback feedback = new Feedback();
        feedback.setAssessment(assessment);
        feedback.setUser(user);
        feedback.setContent(content);
        feedback.setFeedbackType(feedbackType);
        feedback.setTimestamp(LocalDateTime.now());

        return feedbackRepository.save(feedback);
    }

    /**
     * Updates the content or type of an existing feedback entry.
     *
     * @param id the ID of the feedback to update
     * @param content new text content (optional)
     * @param feedbackType new feedback type (optional)
     * @return the updated {@link Feedback}
     * @throws IllegalArgumentException if the feedback does not exist
     */
    public Feedback updateFeedback(Long id, String content, String feedbackType) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback not found"));
        if (content != null) {
            feedback.setContent(content);
        }
        if (feedbackType != null) {
            feedback.setFeedbackType(feedbackType);
        }
        return feedbackRepository.save(feedback);
    }

    /**
     * Deletes a feedback entry by its ID.
     *
     * @param id ID of the feedback to delete
     * @throws IllegalArgumentException if the feedback does not exist
     */
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback not found"));

        feedbackRepository.delete(feedback);
    }
}
