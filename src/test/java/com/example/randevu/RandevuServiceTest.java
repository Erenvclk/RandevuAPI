package com.example.randevu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;


import com.example.randevu.entity.Hizmet;
import com.example.randevu.entity.Musteri;
import com.example.randevu.entity.Randevu;
import com.example.randevu.enums.RandevuDurumu;
import com.example.randevu.exception.CakismaException;
import com.example.randevu.exception.KayitBulunamadiException;
import com.example.randevu.exception.YetkisizIslemException;
import com.example.randevu.repository.RandevuRepository;
import com.example.randevu.service.HizmetService;
import com.example.randevu.service.MusteriService;
import com.example.randevu.service.RandevuService;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class RandevuServiceTest {

    @Mock
    private RandevuRepository randevuRepository;
    @Mock
    private MusteriService musteriService;
    @Mock
    private HizmetService hizmetService;
    @InjectMocks
    private RandevuService randevuService;

    @Test
    void olmayanRandevuIptalEdilirseHataFirlatir() {
        // 1. hazırla: sahteye "bulamadım" cevabını öğret
        when(randevuRepository.findById(99L)).thenReturn(Optional.empty());

        // 2 + 3. çalıştır ve kontrol et: bu hata fırlatılmalı
        assertThrows(KayitBulunamadiException.class,
                () -> randevuService.iptalEt(99L, "ali@test.com", false));
    }

    @Test
    void cakisanSaattekiRandevuReddedilir() {
        // 1. HAZIRLA
        LocalDateTime baslangic = LocalDateTime.of(2026, 12, 20, 10, 0);

        Musteri musteri = new Musteri();
        musteri.setEmail("ali@test.com");

        Hizmet hizmet = new Hizmet();
        hizmet.setSureDk(30);

        when(musteriService.getir(8L)).thenReturn(musteri);
        when(hizmetService.getir(1L)).thenReturn(hizmet);
        when(randevuRepository.existsByBaslangicLessThanAndBitisGreaterThanAndDurumNot(
                baslangic.plusMinutes(30), baslangic, RandevuDurumu.IPTAL))
                .thenReturn(true); // "çakışma var"

        // 2 + 3. ÇALIŞTIR + KONTROL ET
        assertThrows(CakismaException.class,
                () -> randevuService.kaydet(8L, 1L, baslangic, "ali@test.com", false));
    }

    @Test
    void baskasininRandevusuIptalEdilemez() {
        // 1. HAZIRLA: randevu Ali'nin
        Musteri ali = new Musteri();
        ali.setEmail("ali@test.com");

        Randevu randevu = new Randevu();
        randevu.setMusteri(ali);
        randevu.setDurum(RandevuDurumu.BEKLEMEDE);

        when(randevuRepository.findById(5L)).thenReturn(Optional.of(randevu));

        // 2 + 3. ÇALIŞTIR + KONTROL ET: Veli iptal etmeye çalışıyor
        assertThrows(YetkisizIslemException.class,
                () -> randevuService.iptalEt(5L, "veli@test.com", false));
    }

    @Test
    void sahibiRandevusunuIptalEdebilir() {
        // 1. HAZIRLA
        Musteri ali = new Musteri();
        ali.setEmail("ali@test.com");

        Randevu randevu = new Randevu();
        randevu.setMusteri(ali);
        randevu.setDurum(RandevuDurumu.BEKLEMEDE);

        when(randevuRepository.findById(5L)).thenReturn(Optional.of(randevu));
        when(randevuRepository.save(randevu)).thenReturn(randevu);

        // 2. ÇALIŞTIR: Ali kendi randevusunu iptal ediyor
        Randevu sonuc = randevuService.iptalEt(5L, "ali@test.com", false);

        // 3. KONTROL ET
        assertEquals(RandevuDurumu.IPTAL, sonuc.getDurum());
    }

    @Test
    void randevuBaskasinaAktarilamaz() {
        Musteri veli = new Musteri();
        veli.setEmail("veli@test.com");
        Musteri ali = new Musteri();
        ali.setEmail("ali@test.com");

        Randevu randevu = new Randevu();
        randevu.setMusteri(veli);
        randevu.setDurum(RandevuDurumu.BEKLEMEDE);

        when(randevuRepository.findById(5L)).thenReturn(Optional.of(randevu));
        when(musteriService.getir(2L)).thenReturn(ali);

        assertThrows(YetkisizIslemException.class,
                () -> randevuService.guncelle(5L, 2L, 1L,
                        LocalDateTime.of(2026, 12, 20, 10, 0), "veli@test.com", false));
    }

    @Test
    void baskasininRandevusuGoruntulenemez() {
        Musteri ali = new Musteri();
        ali.setEmail("ali@test.com");
        Randevu randevu = new Randevu();
        randevu.setMusteri(ali);

        when(randevuRepository.findById(7L)).thenReturn(Optional.of(randevu));

        assertThrows(YetkisizIslemException.class,
                () -> randevuService.getir(7L, "veli@test.com", false));
    }

    @Test
    void sahibiRandevusunuGoruntuleyebilir() {
        Musteri ali = new Musteri();
        ali.setEmail("ali@test.com");
        Randevu randevu = new Randevu();
        randevu.setMusteri(ali);

        when(randevuRepository.findById(7L)).thenReturn(Optional.of(randevu));

        Randevu sonuc = randevuService.getir(7L, "ali@test.com", false);

        assertEquals(randevu, sonuc);
    }

    @Test
    void adminTumRandevulariGorur() {
        Pageable sayfa = PageRequest.of(0, 10);
        Page<Randevu> tumu = new PageImpl<>(List.of(new Randevu()));
        when(randevuRepository.findAll(sayfa)).thenReturn(tumu);

        Page<Randevu> sonuc = randevuService.listele("admin@test.com", true, null, sayfa);

        assertEquals(tumu, sonuc);
    }

    @Test
    void musteriSadeceKendiListesiniGorur() {
        Pageable sayfa = PageRequest.of(0, 10);
        Page<Randevu> kendi = new PageImpl<>(List.of(new Randevu()));
        when(randevuRepository.findByMusteriEmail("veli@test.com", sayfa)).thenReturn(kendi);

        // başkasının id'si (2L) verilse de yok sayılmalı
        Page<Randevu> sonuc = randevuService.listele("veli@test.com", false, 2L, sayfa);

        assertEquals(kendi, sonuc);
    }
}