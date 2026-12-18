package com.companies.impetus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Data {
    private static final int MAX_INSTANCES = 3;
    private static final List<Data> INSTANCES = new ArrayList<>(MAX_INSTANCES);
    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    private final int instanceId;

    // Private constructor prevents direct instantiation
    private Data(int instanceId) {
        this.instanceId = instanceId;
    }

    public static synchronized Data getInstance() {
        // Create new instances until the cap of 3 is reached
        if (INSTANCES.size() < MAX_INSTANCES) {
            Data instance = new Data(INSTANCES.size() + 1);
            INSTANCES.add(instance);
            return instance;
        }
        
        // Cycle through existing 3 instances using modulo arithmetic
        int index = Math.abs(COUNTER.getAndIncrement() % MAX_INSTANCES);
        return INSTANCES.get(index);
    }

    // Returns any currently available instance from the list
    public static synchronized Data getRandomInstance() {
        if (INSTANCES.isEmpty()) {
            Data instance = new Data(1);
            INSTANCES.add(instance);
            return instance;
        }

        int randomIndex = ThreadLocalRandom.current().nextInt(INSTANCES.size());
        return INSTANCES.get(randomIndex);
    }

    public int getInstanceId() {
        return instanceId;
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 6; i++) {
            Data d = Data.getInstance();
            System.out.println("Call " + i + " -> Instance ID: " + d.getInstanceId() + " (" + d + ")");
        }
    }




}