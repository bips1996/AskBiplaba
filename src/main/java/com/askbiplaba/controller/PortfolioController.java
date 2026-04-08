package com.askbiplaba.controller;

import com.askbiplaba.dto.response.PortfolioResponse;
import com.askbiplaba.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    /**
     * Fetch portfolio data from the configured default URL
     * 
     * @return PortfolioResponse with structured portfolio data
     */
    @GetMapping
    public ResponseEntity<PortfolioResponse> fetchPortfolio() {
        log.info("Received request to fetch portfolio data");
        PortfolioResponse portfolio = portfolioService.fetchPortfolio();
        log.info("Successfully fetched portfolio for: {}", portfolio.name());
        return ResponseEntity.ok(portfolio);
    }

    /**
     * Fetch portfolio data from a custom URL
     * 
     * @param url Portfolio website URL
     * @return PortfolioResponse with structured portfolio data
     */
    @GetMapping("/custom")
    public ResponseEntity<PortfolioResponse> fetchCustomPortfolio(
            @RequestParam("url") String url) {
        log.info("Received request to fetch portfolio data from custom URL: {}", url);
        PortfolioResponse portfolio = portfolioService.fetchPortfolio(url);
        log.info("Successfully fetched portfolio for: {}", portfolio.name());
        return ResponseEntity.ok(portfolio);
    }
}
