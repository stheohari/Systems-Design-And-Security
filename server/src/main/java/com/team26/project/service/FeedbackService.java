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

@Service
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           AssessmentRepository assessmentRepository,
                           UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.assessmentRepository = assessmentRepository;
        this.userRepository = userRepository;
    }

    //call all feedbackq
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    //get the feedback by id
    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found with id: " + id));
    }


    //get feedback  for a specific assessment 
    public List<Feedback> getFeedbackForAssessment(Long assessmentId) {
        Assessment a = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with id: " + assessmentId));
        return feedbackRepository.findByAssessment(a);
    }

    //create a new feedback
    public Feedback createFeedback(Long assessmentId, Long userId, String content, String feedbackType) {

        Assessment a = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found"));

        User u = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Feedback f = new Feedback();
        f.setAssessment(a);
        f.setUser(u);
        f.setContent(content);
        f.setFeedbackType(feedbackType);
        f.setTimestamp(LocalDateTime.now());

        return feedbackRepository.save(f);
    }

    //update Feedback
    public Feedback updateFeedback(Long id, String content, String feedbackType) {
        Feedback f = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found"));

        if (content != null) f.setContent(content);
        if (feedbackType != null) f.setFeedbackType(feedbackType);

        return feedbackRepository.save(f);
    }

    //delete feedback
    public void deleteFeedback(Long id) {
        Feedback f = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found"));
        feedbackRepository.delete(f);
    }
}
