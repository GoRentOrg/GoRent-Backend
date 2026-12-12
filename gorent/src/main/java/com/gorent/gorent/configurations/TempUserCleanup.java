package com.gorent.gorent.configurations;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.repository.TempUserRepository;

@Component 
public class TempUserCleanup {

    private final TempUserRepository tempUserRepository;

    public TempUserCleanup(TempUserRepository tempUserRepository) {
        this.tempUserRepository = tempUserRepository;
    }

    @Scheduled (fixedRate = 10 * 60 * 1000)   // every 10 minutes
    @Transactional 
    public void removeAbandoned() {
        tempUserRepository.deleteExpired(java.time.Instant.now());
    }
}