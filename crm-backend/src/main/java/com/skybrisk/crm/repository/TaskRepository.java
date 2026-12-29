package com.skybrisk.crm.repository;

import com.skybrisk.crm.model.Task;
import com.skybrisk.crm.model.TaskPriority;
import com.skybrisk.crm.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
            SELECT t FROM Task t
            WHERE (:assignedToId IS NULL OR t.assignedTo.id = :assignedToId)
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Task> findFiltered(
            @Param("assignedToId") Long assignedToId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("search") String search,
            Pageable pageable
    );

    long countByStatus(TaskStatus status);
    long countByAssignedToId(Long assignedToId);
    long countByAssignedToIdAndStatus(Long assignedToId, TaskStatus status);

    @Query("""
            SELECT t FROM Task t
            WHERE (:assignedToId IS NULL OR t.assignedTo.id = :assignedToId)
              AND t.status <> com.skybrisk.crm.model.TaskStatus.COMPLETED
              AND t.dueDate IS NOT NULL
              AND t.dueDate <= :dueBefore
            ORDER BY t.dueDate ASC
            """)
    List<Task> findUpcomingOrOverdueTasks(
            @Param("assignedToId") Long assignedToId,
            @Param("dueBefore") LocalDate dueBefore
    );
}
