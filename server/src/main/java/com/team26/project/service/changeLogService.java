package com.team26.project.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;
import com.team26.project.domain.ChangeLog;
import com.team26.project.domain.User;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.AssessmentStateRepository;
import com.team26.project.repository.ChangeLogRepository;
import com.team26.project.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class changeLogService {
    
    private final ChangeLogRepository changeLogRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentStateRepository assessmentStateRepository;
    private final UserRepository userRepository;


    /**
     * Constructs a new {@code ChangeLogService} with the required dependencies.
     * 
     * @param changeLogRepository changeLogRepository repository for managing {@link ChangeLog} entities.
     * @param assessmentRepository repository for retrieving {@link Assessment} entities
     * @param assessmentStateRepository  repository for retrieving {@link AssessmentState} entities
     * @param userRepository repository for retrieving {@link User} entities
     */
    public changeLogService (ChangeLogRepository changeLogRepository,
                             AssessmentRepository assessmentRepository,
                             AssessmentStateRepository assessmentStateRepository,
                             UserRepository userRepository ){
            this.changeLogRepository = changeLogRepository;
            this.assessmentRepository = assessmentRepository;
            this.assessmentStateRepository = assessmentStateRepository;
            this.userRepository = userRepository;
    }

    /**
     * Retrieves a specific change log entry by its ID.
     *
     * @param id the change log identifier
     * @return the matching {@link ChangeLog}
     * @throws ResponseStatusException if no change log exists with the given ID
     */
    public ChangeLog getLogById(Long id) {
        return changeLogRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "ChangeLog not found with id: " + id));
    }


    /**
     * Retrieves all change logs associated with a specific assessment.
     * 
     * @param assessmentId the ID of assessment 
     * @return list of {@link changeLog } entries for the assessment
     * @throws ResponseStatusException if the assessment does not exist
     */
    public List<ChangeLog> getLogsForAssessment(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found with id: " + assessmentId));

        return changeLogRepository.findByChangedState_Assessment(assessment);
    }

    /**
     * Retrieves all change logs linked to a specific assessment state.
     *
     * @param stateId the ID of the assessment state
     * @return list of {@link ChangeLog} entries for that state
     * @throws ResponseStatusException if the assessment state does not exist
     */
    public List<ChangeLog> getLogsForState(Long stateId) {
        AssessmentState state = assessmentStateRepository.findById(stateId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "AssessmentState not found with id: " + stateId));

        return changeLogRepository.findByChangedState(state);
    }
    /**
     * Retrieves all change logs authored by a specific user.
     *
     * @param userId the ID of the user
     * @return list of {@link ChangeLog} entries created by the user
     * @throws ResponseStatusException if the user does not exist
     */
    public List<ChangeLog> getLogsForAuthor(Long userId) {
        User author = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + userId));

        return changeLogRepository.findByAuthor(author);
    }
    
    public ChangeLog recordChange(Long stateId, Long authorId, String summary) {
        AssessmentState state = assessmentStateRepository.findById(stateId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "AssessmentState not found with id: " + stateId));
        User author = userRepository.findById(authorId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + authorId));
        ChangeLog log = new ChangeLog();
        log.setChangedState(state);
        log.setAuthor(author);
        log.setSummary(summary);

        return changeLogRepository.save(log);
    }
}
