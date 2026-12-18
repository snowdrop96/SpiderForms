package com.spiderforms.repository;

import com.spiderforms.entity.Form;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FormRepository extends JpaRepository<Form, Long> {
    List<Form> findByCreatedBy_LoginId(String loginId);

    boolean existsByCreatedBy_Id(Long userId);

// This method retrieves all forms that are available to a student based on their department, year, and course. It uses a custom JPQL query to filter the forms based on the specified criteria. The query checks if the targetDepartment, targetYear, and targetCourse fields of the Form entity are either null (indicating that the form is available to all students) or match the provided parameters. This allows for flexible filtering of forms based on the student's attributes.
    @Query("""
    SELECT f FROM Form f
    WHERE (f.targetDepartment IS NULL OR
             LOWER(TRIM(f.targetDepartment)) = LOWER(TRIM(:department)))
      AND (f.targetYear IS NULL OR f.targetYear = :year)
      AND (f.targetCourse IS NULL OR
             LOWER(TRIM(f.targetCourse)) = LOWER(TRIM(:course)))
    """)
    List<Form> findFormsForStudent(
            @Param("department") String department,
            @Param("year") Integer year,
            @Param("course") String course
    );

    long countByCreatedBy_LoginId(String loginId);
}
