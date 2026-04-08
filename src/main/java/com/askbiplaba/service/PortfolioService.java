package com.askbiplaba.service;

import com.askbiplaba.dto.response.PortfolioResponse;

/**
 * Service for fetching and parsing portfolio website data
 */
public interface PortfolioService {
    
    /**
     * Fetch and parse portfolio data from the configured portfolio URL
     * 
     * @return PortfolioResponse with structured portfolio data
     */
    PortfolioResponse fetchPortfolio();
    
    /**
     * Fetch and parse portfolio data from a custom URL
     * 
     * @param url Portfolio website URL
     * @return PortfolioResponse with structured portfolio data
     */
    PortfolioResponse fetchPortfolio(String url);
}
