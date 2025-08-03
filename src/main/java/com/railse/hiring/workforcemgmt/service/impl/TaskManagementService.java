package com.railse.hiring.workforcemgmt.service;

import com.railse.hiring.workforcemgmt.dto.*;
import java.util.List;
import com.railse.hiring.workforcemgmt.model.enums.Priority;

public interface TaskManagementService {
    List<TaskManagementDto> createTasks(TaskCreateRequest request);
    List<TaskManagementDto> updateTasks(UpdateTaskRequest request);
    String assignByReference(AssignByReferenceRequest request);
    List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);
    TaskManagementDto findTaskById(Long id);
    TaskManagementDto updateTaskPriority(Long taskId, Priority priority);
    List<TaskManagementDto> findTasksByPriority(Priority priority);
    TaskManagementDto addComment(Long taskId, CreateCommentRequest request);
}