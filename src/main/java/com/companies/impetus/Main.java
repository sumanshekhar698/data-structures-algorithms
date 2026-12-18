package com.companies.impetus;

public class Main {

    public static void main(String[] args) {
        String input = "abbcccdeeeefggbbh";
        System.out.print(buildConcurrentFrequencyString(input));//ab2c3de4fg2b2h
    }

    static String buildConcurrentFrequencyString(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }

        StringBuilder res = new StringBuilder();
        int i = 0;
        int count = 1;

        while (i < str.length()) {
            if (i + 1 < str.length() && str.charAt(i + 1) == str.charAt(i)) {
                count++;
            } else {
                res.append(str.charAt(i));
                if (count > 1) {
                    res.append(count);
                }
                count = 1;
            }
            i++;
        }

        return res.toString();
    }
}