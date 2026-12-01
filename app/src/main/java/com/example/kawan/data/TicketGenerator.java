package com.example.kawan.data;

import java.util.UUID;

public class TicketGenerator {
    public static String generate() {
        return "SZ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }
}