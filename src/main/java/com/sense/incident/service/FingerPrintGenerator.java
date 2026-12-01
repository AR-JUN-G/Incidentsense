package com.sense.incident.service;

import java.time.Clock;

import org.springframework.stereotype.Component;

@Component
public class FingerPrintGenerator {

    private final Clock clock;

    public FingerPrintGenerator(Clock clock) {
        this.clock = clock;
    }
}
