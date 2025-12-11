package com.team26.project;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Feedback;
import com.team26.project.domain.User;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.FeedbackRepository;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.FeedbackService;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    private static final Long FEEDBACK_ID = 1L;
    private static final Long ASSESSMENT_ID = 2L;
    private static final Long USER_ID = 3L;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FeedbackService classUnderTest;

    @Test
    void getFeedbackById_whenExists_returnsFeedback() {
        Feedback feedback = new Feedback();
        when(feedbackRepository.findById(FEEDBACK_ID)).thenReturn(Optional.of(feedback));

        Feedback result = classUnderTest.getFeedbackById(FEEDBACK_ID);

        assertThat(result).isSameAs(feedback);

        verify(feedbackRepository).findById(FEEDBACK_ID);
        verifyNoMoreInteractions(feedbackRepository);
        verifyNoInteractions(assessmentRepository, userRepository);
    }

    @Test
    void getFeedbackById_whenMissing_throwsException() {
        when(feedbackRepository.findById(FEEDBACK_ID)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> classUnderTest.getFeedbackById(FEEDBACK_ID)
        );

        assertThat(ex.getMessage()).contains("Feedback not found");

        verify(feedbackRepository).findById(FEEDBACK_ID);
        verifyNoMoreInteractions(feedbackRepository);
        verifyNoInteractions(assessmentRepository, userRepository);
    }

    @Test
    void getFeedbackForAssessment_whenAssessmentMissing_throwsException() {
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> classUnderTest.getFeedbackForAssessment(ASSESSMENT_ID)
        );

        assertThat(ex.getMessage()).contains("Assessment not found");

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verifyNoMoreInteractions(assessmentRepository);
        verifyNoInteractions(feedbackRepository, userRepository);
    }

    @Test
    void createFeedback_whenValid_savesAndReturnsFeedback() {
        Assessment assessment = new Assessment();
        User user = new User();
        Feedback savedFeedback = new Feedback();

        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(assessment));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedback);

        Feedback result = classUnderTest.createFeedback(
                ASSESSMENT_ID, USER_ID, "text", "INTERNAL"
        );

        assertThat(result).isSameAs(savedFeedback);

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verify(userRepository).findById(USER_ID);
        verify(feedbackRepository).save(any(Feedback.class));

        verifyNoMoreInteractions(assessmentRepository, userRepository, feedbackRepository);
    }

    @Test
    void deleteFeedback_whenMissing_throwsException() {
        when(feedbackRepository.findById(FEEDBACK_ID)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> classUnderTest.deleteFeedback(FEEDBACK_ID)
        );

        assertThat(ex.getMessage()).contains("Feedback not found");

        verify(feedbackRepository).findById(FEEDBACK_ID);
        verifyNoMoreInteractions(feedbackRepository);
        verifyNoInteractions(assessmentRepository, userRepository);
    }
}
