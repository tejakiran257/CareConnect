package com.careconnect.entity;

/**
 * 5-stage trip lifecycle from booking to safe drop-off, plus CANCELLED.
 * 1. BOOKED       - Family created trip and pickup OTP was generated.
 * 2. CONFIRMED    - Assigned companion accepted and is heading for pickup.
 * 3. PICKED_UP    - Companion verified the family's pickup OTP and collected the elder.
 * 4. AT_HOSPITAL  - Elder and companion arrived at the hospital for the visit.
 * 5. COMPLETED    - Return drop-off completed safely; eligible for review.
 */
public enum TripStatus {
    BOOKED,
    CONFIRMED,
    PICKED_UP,
    AT_HOSPITAL,
    COMPLETED,
    CANCELLED
}
