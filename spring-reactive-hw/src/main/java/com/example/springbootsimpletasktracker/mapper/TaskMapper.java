package com.example.springbootsimpletasktracker.mapper;

import com.example.springbootsimpletasktracker.entity.Task;
import com.example.springbootsimpletasktracker.web.model.request.UpsertTaskRequest;
import com.example.springbootsimpletasktracker.web.model.response.TaskResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;


@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {UserMapper.class}
)
public interface TaskMapper {


    Task requestToTask(UpsertTaskRequest request);

    TaskResponse taskToResponse(Task task);
}