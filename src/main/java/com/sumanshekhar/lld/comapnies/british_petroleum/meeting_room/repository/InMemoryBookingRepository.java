package com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.repository;

import com.sumanshekhar.lld.comapnies.british_petroleum.meeting_room.models.Booking;

import java.util.Collections;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

class InMemoryBookingRepository implements BookingRepository {
    private final Map<String, Booking> bookingsById = new ConcurrentHashMap<>();
    private final Map<String, NavigableSet<Booking>> bookingsByRoom = new ConcurrentHashMap<>();

    @Override
    public void save(Booking booking) {
        bookingsById.put(booking.bookingId(), booking);
        bookingsByRoom
            .computeIfAbsent(booking.room(), r -> new TreeSet<>(Booking.BY_START_THEN_ID))
            .add(booking);
    }

    @Override
    public Booking findById(String bookingId) {
        return bookingsById.get(bookingId);
    }

    @Override
    public Booking removeById(String bookingId) {
        Booking removed = bookingsById.remove(bookingId);
        if (removed != null) {
            NavigableSet<Booking> roomBookings = bookingsByRoom.get(removed.room());
            if (roomBookings != null) {
                roomBookings.remove(removed);
                if (roomBookings.isEmpty()) {
                    bookingsByRoom.remove(removed.room(), Collections.emptyNavigableSet());
                }
            }
        }
        return removed;
    }

    @Override
    public NavigableSet<Booking> findByRoomSorted(String room) {
        return bookingsByRoom.getOrDefault(room, Collections.emptyNavigableSet());
    }
}