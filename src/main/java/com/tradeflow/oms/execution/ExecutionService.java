package com.tradeflow.oms.execution;

import com.tradeflow.oms.execution.dto.ExecutionResponse;
import com.tradeflow.oms.execution.dto.ExecutionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final ExecutionRepository executionRepository;
    private final ExecutionMapper executionMapper;

    @Transactional(readOnly = true)
    public List<ExecutionResponse> getAllExecutions() {
        return executionRepository.findAll().stream()
                .map(executionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ExecutionResponse> getExecutionsByOrderId(Long orderId) {
        return executionRepository.findByOrderId(orderId).stream()
                .map(executionMapper::toResponse)
                .collect(Collectors.toList());
    }
}
