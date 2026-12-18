package com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.models;

import java.time.Instant;
import java.util.Comparator;

public record Booking(
        String bookingId,
        String room,
        Instant start,
        Instant end,
        String organiser
) {
    public static final Comparator<Booking> BY_START_THEN_ID = Comparator
            .comparing(Booking::start)
            .thenComparing(Booking::end)
            .thenComparing(Booking::bookingId);

    boolean overlaps(Instant otherStart, Instant otherEnd) {
        // Two half-open intervals [start, end) and [otherStart, otherEnd) overlap
        // iff start < otherEnd && otherStart < end.
        return this.start.isBefore(otherEnd) && otherStart.isBefore(this.end);
    }
}