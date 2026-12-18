
package com.spiderforms.repository;

import com.spiderforms.entity.SubmissionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// This interface is a Spring Data JPA repository for the SubmissionAnswer entity. It provides methods to perform CRUD operations and custom queries on the SubmissionAnswer table in the database.
// The query method findBySubmission_Id(Long submissionId) is useful for retrieving all submission answers associated with a specific form submission. This can be helpful for analyzing and managing the responses to a particular form submission.
// we can find all submission answers for a specific form submission by using the findBySubmission_Id method, which takes the ID of the form submission as a parameter and returns a list of SubmissionAnswer objects associated with that submission.

public interface SubmissionAnswerRepository extends JpaRepository<SubmissionAnswer, Long> {

    List<SubmissionAnswer> findBySubmission_Id(Long submissionId);

    Optional<SubmissionAnswer> findBySubmission_IdAndField_Id(
            Long submissionId,
            Long fieldId
    );

    @Query("""
            select answer
            from SubmissionAnswer answer
            join fetch answer.submission
            join fetch answer.field
            where answer.submission.id in :submissionIds
            """)
    List<SubmissionAnswer> findWithSubmissionAndFieldBySubmissionIds(
            @Param("submissionIds") List<Long> submissionIds);

    void deleteBySubmission_Id(Long submissionId);
}
