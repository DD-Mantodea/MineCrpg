package com.mantodea.minecrpg.navigation.query;

public record NavQueryTimings(
    double overlayMs,
    double deriveMs,
    double searchMs,
    double smoothMs,
    double totalMs
) {}
