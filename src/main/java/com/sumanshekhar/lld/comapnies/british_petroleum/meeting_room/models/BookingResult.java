package com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.models;


sealed interface BookingResult permits BookingResult.Confirmed, BookingResult.Rejected {
    record Confirmed(Booking booking) implements BookingResult {
    }

    record Rejected(String reason) implements BookingResult {
    }
}