package com.companies.impetus;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class EqualsHashCodeDemo {

    static final class UserKey {
        private final String id;

        UserKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof UserKey other)) return false;
            return Objects.equals(id, other.id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }
    }

    public static void main(String[] args) {
        Map<UserKey, Integer> balances = new HashMap<>();
        balances.put(new UserKey("A"), 566);

        // Works because equals() is true AND hashCode() matches
        System.out.println(balances.get(new UserKey("A"))); // 566
    }
}