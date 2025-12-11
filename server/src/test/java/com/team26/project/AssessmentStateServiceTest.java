package com.team26.project;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.AssessmentStateRepository;
import com.team26.project.service.AssessmentStateService;
import com.team26.project.service.UserService;

@ExtendWith(MockitoExtension.class)
class AssessmentStateServiceTest {

    private static final Long ASSESSMENT_ID = 1L;
    private static final Long USER_ID = 10L;

    @Mock
    private AssessmentStateRepository stateRepository;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private AssessmentStateService classUnderTest;

    @Test
    void getHistoryForAssessment_whenAssessmentExists_returnsHistory() {
        Assessment assessment = new Assessment();
        AssessmentState s1 = new AssessmentState();
        AssessmentState s2 = new AssessmentState();
        List<AssessmentState> history = List.of(s1, s2);

        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(assessment));
        when(stateRepository.findByAssessmentOrderByTimestampAsc(assessment)).thenReturn(history);

        List<AssessmentState> result = classUnderTest.getHistoryForAssessment(ASSESSMENT_ID);

        assertThat(result).isEqualTo(history);
        assertThat(result.size()).isEqualTo(2);

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verify(stateRepository).findByAssessmentOrderByTimestampAsc(assessment);
        verifyNoMoreInteractions(assessmentRepository, stateRepository);
        verifyNoInteractions(userService);
    }

    @Test
    void getHistoryForAssessment_whenAssessmentMissing_throwsNotFound() {
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.getHistoryForAssessment(ASSESSMENT_ID)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getReason()).contains("Assessment not found");

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verifyNoMoreInteractions(assessmentRepository);
        verifyNoInteractions(stateRepository, userService);
    }

    @Test
    void getLatestStateFromHistory_whenNoStates_returnsNull() {
        Assessment assessment = new Assessment();

        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(assessment));
        when(stateRepository.findByAssessmentOrderByTimestampDesc(assessment))
                .thenReturn(Collections.emptyList());

        AssessmentState latest = classUnderTest.getLatestStateFromHistory(ASSESSMENT_ID);

        assertThat(latest).isNull();

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verify(stateRepository).findByAssessmentOrderByTimestampDesc(assessment);
        verifyNoMoreInteractions(assessmentRepository, stateRepository);
        verifyNoInteractions(userService);
    }
}