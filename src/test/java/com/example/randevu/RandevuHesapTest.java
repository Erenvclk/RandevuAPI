package com.example.randevu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

public class RandevuHesapTest {

    @Test
    void bitisZamaniDogruHesaplanir() {
        LocalDateTime baslangic = LocalDateTime.of(2026, 12, 20, 10, 0); // 1. hazırla

        LocalDateTime bitis = baslangic.plusMinutes(30); // 2. çalıştır

        assertEquals(LocalDateTime.of(2026, 12, 20, 10, 30), bitis); // 3. kontrol et
    }
}
