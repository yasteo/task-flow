package com.example.task_flow.tasks.repository;

import com.example.task_flow.tasks.entity.TaskEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    Page<TaskEntity> findAllByProject_Id(Pageable pageable, Long id);

    boolean existsByProject_Id(Long id);
}
