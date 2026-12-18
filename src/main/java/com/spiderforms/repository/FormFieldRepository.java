package com.spiderforms.repository;

import com.spiderforms.entity.FormField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormFieldRepository extends JpaRepository<FormField, Long> {
    List<FormField> findByForm_Id(Long formId);

}
