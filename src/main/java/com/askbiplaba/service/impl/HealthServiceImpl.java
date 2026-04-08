package com.askbiplaba.service.impl;

import com.askbiplaba.dto.response.HealthResponse;
import com.askbiplaba.service.HealthService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class HealthServiceImpl implements HealthService {

    @Override
    public HealthResponse getHealth() {
        return new HealthResponse("UP", LocalDateTime.now(), "AskBiplaba");
    }
}
