package com.team26.project;
import com.team26.project.service.AssessmentService;


import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AssessmentServiceTest {

    private static final Long ASSESSMENT_ID = 1L;
    private static final String MODULE_CODE = "COM2008";
    private static final Long SETTER_ID = 10L;
    private static final Long CHECKER_ID = 20L;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AssessmentService classUnderTest;

    @Test
    void getAssessmentById_whenAssessmentExists_returnsAssessment() {
        Assessment assessment = new Assessment();
        assessment.setAssessmentId(ASSESSMENT_ID);

        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(assessment));

        Assessment result = classUnderTest.getAssessmentById(ASSESSMENT_ID);

        assertThat(result).isNotNull();
        assertThat(result.getAssessmentId()).isEqualTo(ASSESSMENT_ID);

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verifyNoMoreInteractions(assessmentRepository);
        verifyNoInteractions(moduleRepository, userRepository);
    }

    @Test
    void getAssessmentById_whenAssessmentMissing_throwsException() {
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> classUnderTest.getAssessmentById(ASSESSMENT_ID)
        );

        assertThat(ex.getMessage()).contains("Assessment not found");

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verifyNoMoreInteractions(assessmentRepository);
        verifyNoInteractions(moduleRepository, userRepository);
    }

    @Test
    void createAssessment_whenModuleMissing_throwsExceptionAndDoesNotSave() {
        AssessmentDTO dto = new AssessmentDTO();
        dto.setModuleCode(MODULE_CODE);

        when(moduleRepository.findById(MODULE_CODE)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> classUnderTest.createAssessment(dto)
        );

        assertThat(ex.getMessage()).contains("Module not found");

        verify(moduleRepository).findById(MODULE_CODE);
        verifyNoMoreInteractions(moduleRepository);
        verifyNoInteractions(userRepository, assessmentRepository);
    }

    @Test
    void createAssessment_whenValid_savesAndReturnsAssessment() {
        AssessmentDTO dto = new AssessmentDTO();
        dto.setModuleCode(MODULE_CODE);
        dto.setType("EXAM");
        dto.setTitle("Final Exam");
        dto.setTeamMarked(false);
        dto.setAutograded(true);
        dto.setDate(LocalDate.of(2025, 1, 10));
        dto.setSetterId(SETTER_ID);
        dto.setCheckerId(CHECKER_ID);

        Module module = new Module();
        User setter = new User();
        setter.setId(SETTER_ID);
        User checker = new User();
        checker.setId(CHECKER_ID);

        Assessment savedAssessment = new Assessment();
        savedAssessment.setAssessmentId(ASSESSMENT_ID);

        when(moduleRepository.findById(MODULE_CODE)).thenReturn(Optional.of(module));
        when(userRepository.findById(SETTER_ID)).thenReturn(Optional.of(setter));
        when(userRepository.findById(CHECKER_ID)).thenReturn(Optional.of(checker));
        when(assessmentRepository.save(any(Assessment.class))).thenReturn(savedAssessment);

        Assessment result = classUnderTest.createAssessment(dto);

        assertThat(result).isNotNull();
        assertThat(result.getAssessmentId()).isEqualTo(ASSESSMENT_ID);

        verify(moduleRepository).findById(MODULE_CODE);
        verify(userRepository).findById(SETTER_ID);
        verify(userRepository).findById(CHECKER_ID);
        verify(assessmentRepository).save(any(Assessment.class));
        verifyNoMoreInteractions(moduleRepository, userRepository, assessmentRepository);
    }

    @Test
    void deleteAssessment_whenAssessmentMissing_throwsException() {
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> classUnderTest.deleteAssessment(ASSESSMENT_ID)
        );

        assertThat(ex.getMessage()).contains("Assessment not found");

        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verifyNoMoreInteractions(assessmentRepository);
        verifyNoInteractions(moduleRepository, userRepository);
    }
}
