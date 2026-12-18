package com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.repository;

import com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.models.Booking;

import java.util.NavigableSet;

interface BookingRepository {
    void save(Booking booking);

    Booking findById(String bookingId);

    Booking removeById(String bookingId);

    NavigableSet<Booking> findByRoomSorted(String room);
}