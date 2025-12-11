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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.AssessmentState;
import com.team26.project.domain.ChangeLog;
import com.team26.project.domain.User;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.AssessmentStateRepository;
import com.team26.project.repository.ChangeLogRepository;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.changeLogService;

@ExtendWith(MockitoExtension.class)
class ChangeLogServiceTest{

    private static final Long LOG_ID = 1L;
    private static final Long ASSESSMENT_ID = 2L;
    private static final Long STATE_ID = 3L;
    private static final Long USER_ID = 4L;

    @Mock
    private ChangeLogRepository changeLogRepository;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private AssessmentStateRepository assessmentStateRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private changeLogService classUnderTest;

    @Test
    void getLogById_whenLogExists_returnsLog() {
        ChangeLog log = new ChangeLog();
        when(changeLogRepository.findById(LOG_ID)).thenReturn(Optional.of(log));

        ChangeLog result = classUnderTest.getLogById(LOG_ID);

        assertThat(result).isSameAs(log);
        verify(changeLogRepository).findById(LOG_ID);
        verifyNoMoreInteractions(changeLogRepository);
        verifyNoInteractions(assessmentRepository, assessmentStateRepository, userRepository);
    }

    @Test
    void getLogById_whenLogMissing_throwsNotFound() {
        when(changeLogRepository.findById(LOG_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.getLogById(LOG_ID)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getReason()).contains("ChangeLog not found");

        verify(changeLogRepository).findById(LOG_ID);
        verifyNoMoreInteractions(changeLogRepository);
        verifyNoInteractions(assessmentRepository, assessmentStateRepository, userRepository);
    }

    @Test
    void getLogsForAssessment_whenAssessmentMissing_throwsNotFound() {
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.getLogsForAssessment(ASSESSMENT_ID)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getReason()).contains("Assessment not found");

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verifyNoMoreInteractions(assessmentRepository);
        verifyNoInteractions(changeLogRepository, assessmentStateRepository, userRepository);
    }

    @Test
    void recordChange_whenValid_savesAndReturnsLog() {
        AssessmentState state = new AssessmentState();
        User author = new User();
        ChangeLog savedLog = new ChangeLog();

        when(assessmentStateRepository.findById(STATE_ID)).thenReturn(Optional.of(state));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(author));
        when(changeLogRepository.save(any(ChangeLog.class))).thenReturn(savedLog);

        ChangeLog result = classUnderTest.recordChange(STATE_ID, USER_ID, "summary");

        assertThat(result).isSameAs(savedLog);

        verify(assessmentStateRepository).findById(STATE_ID);
        verify(userRepository).findById(USER_ID);
        verify(changeLogRepository).save(any(ChangeLog.class));
        verifyNoMoreInteractions(assessmentStateRepository, userRepository, changeLogRepository);
        verifyNoInteractions(assessmentRepository);
    }
}
