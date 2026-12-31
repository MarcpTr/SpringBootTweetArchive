package com.tweetarchive.main.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
public class CacheManagementService {

    private final SpringTemplateEngine templateEngine;

    /**
     * Invalidates the in-memory Thymeleaf template cache. The templates are
     * loaded again from their configured locations when they are requested.
     */
    public void clearTemplateCache() {
        templateEngine.clearTemplateCache();
    }
}
