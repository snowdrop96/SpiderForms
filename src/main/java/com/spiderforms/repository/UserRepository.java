
package com.spiderforms.repository;

import com.spiderforms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLoginId(String loginId);

    boolean existsByLoginId(String loginId);

    // Get all distinct departments containing active students
    @Query("""
        SELECT DISTINCT u.department
        FROM User u
        WHERE u.role = :#{T(com.spiderforms.entity.Role).STUDENT}
        AND u.department IS NOT NULL
        AND u.active = true
        AND TRIM(u.department) <> ''
        ORDER BY u.department
    """)
    List<String> findDistinctStudentDepartments();

    // Get departments offering a particular course
    @Query("""
        SELECT DISTINCT u.department
        FROM User u
        WHERE u.role = :#{T(com.spiderforms.entity.Role).STUDENT}
        AND u.course = :course
        AND u.department IS NOT NULL
        AND TRIM(u.department) <> ''
        AND u.active = true
        ORDER BY u.department
    """)
    List<String> findDistinctStudentDepartmentsByCourse(
            @Param("course") String course
    );

    // Get academic years for a department and optionally a course
    @Query("""
        SELECT DISTINCT u.year
        FROM User u
        WHERE u.role = :#{T(com.spiderforms.entity.Role).STUDENT}
        AND u.department = :department
        AND (:course IS NULL OR u.course = :course)
        AND u.year IS NOT NULL
        AND u.active = true
        ORDER BY u.year
    """)
    List<Integer> findDistinctStudentYears(
            @Param("department") String department,
            @Param("course") String course
    );

    // Get courses belonging to a particular department
    @Query("""
        SELECT DISTINCT u.course
        FROM User u
        WHERE u.role = :#{T(com.spiderforms.entity.Role).STUDENT}
        AND u.department = :department
        AND u.course IS NOT NULL
        AND TRIM(u.course) <> ''
        AND u.active = true
        ORDER BY u.course
    """)
    List<String> findDistinctStudentCourses(
            @Param("department") String department
    );

    // Get all distinct courses across every department
    @Query("""
        SELECT DISTINCT u.course
        FROM User u
        WHERE u.role = :#{T(com.spiderforms.entity.Role).STUDENT}
        AND u.course IS NOT NULL
        AND TRIM(u.course) <> ''
        AND u.active = true
        ORDER BY u.course
    """)
    List<String> findAllDistinctStudentCourses();

    // Get all students
    @Query("""
        SELECT u
        FROM User u
        WHERE u.role = com.spiderforms.entity.Role.STUDENT
        ORDER BY u.name
    """)
    List<User> findAllStudents();

    // Count student by login ID
    @Query("""
        SELECT COUNT(u)
        FROM User u
        WHERE u.role = com.spiderforms.entity.Role.STUDENT
        AND u.loginId = :loginId
    """)
    long countStudentByLoginId(
            @Param("loginId") String loginId
    );
}
