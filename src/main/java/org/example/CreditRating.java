package org.example;

/**
 * Credit rating bands used by the "Client Credit Score Check" feature (Section E - TDD).
 *
 * Score bands (inclusive):
 *   POOR      300 - 579
 *   FAIR      580 - 669
 *   GOOD      670 - 739
 *   VERY_GOOD 740 - 799
 *   EXCELLENT 800 - 850
 */
public enum CreditRating {
    POOR,
    FAIR,
    GOOD,
    VERY_GOOD,
    EXCELLENT
}
