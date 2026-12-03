package com.example.randevu.service;

import java.time.LocalDateTime;


import org.springframework.stereotype.Service;

import com.example.randevu.entity.Hizmet;
import com.example.randevu.entity.Musteri;
import com.example.randevu.entity.Randevu;
import com.example.randevu.enums.RandevuDurumu;
import com.example.randevu.exception.CakismaException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.randevu.repository.RandevuRepository;
import com.example.randevu.exception.KayitBulunamadiException;
import com.example.randevu.exception.YetkisizIslemException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RandevuService {
    private final RandevuRepository randevuRepository;
    private final MusteriService musteriService;
    private final HizmetService hizmetService;

    public Randevu kaydet(Long musteriId, Long hizmetId, LocalDateTime baslangic, String email, boolean admin) {
        Musteri musteri = musteriService.getir(musteriId);
        yetkiKontrol(musteri, email, admin, "Başkası adına randevu alamazsınız");
        // if (!admin && !musteri.getEmail().equals(email)) {
        // throw new YetkisizIslemException("Başkası adına randevu alamazsınız");
        // }

        Hizmet hizmet = hizmetService.getir(hizmetId);
        LocalDateTime bitis = baslangic.plusMinutes(hizmet.getSureDk());
        if (randevuRepository.existsByBaslangicLessThanAndBitisGreaterThanAndDurumNot(
                bitis, baslangic, RandevuDurumu.IPTAL)) {
            throw new CakismaException("Bu saat aralığında başka bir randevu var");
        }
        Randevu randevu = new Randevu();
        randevu.setMusteri(musteri);
        randevu.setHizmet(hizmet);
        randevu.setBaslangic(baslangic);
        randevu.setBitis(bitis);
        randevu.setDurum(RandevuDurumu.BEKLEMEDE);
        return randevuRepository.save(randevu);
    }

    public Randevu getir(Long id) {
        Randevu randevu = randevuRepository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Randevu bulunamadı"));
        return randevu;
    }

    public Randevu getir(Long id, String email, boolean admin) {
        Randevu randevu = getir(id);
        yetkiKontrol(randevu.getMusteri(), email, admin, "Bu randevu size ait değil");
        return randevu;
    }

    public Page<Randevu> listele(String email, boolean admin, Long musteriId, Pageable pageable) {
        if (!admin) {
            return randevuRepository.findByMusteriEmail(email, pageable);
        }
        if (musteriId != null) {
            return randevuRepository.findByMusteriId(musteriId, pageable);
        }
        return randevuRepository.findAll(pageable);
    }

    public void sil(Long id) {
        Randevu randevu = getir(id);
        randevuRepository.delete(randevu);
    }

    public Randevu guncelle(Long id, Long musteriId, Long hizmetId, LocalDateTime baslangic, String email,
            boolean admin) {

        Randevu mevcut = getir(id);

        yetkiKontrol(mevcut.getMusteri(), email, admin, "Bu randevu size ait değil");

        if (mevcut.getDurum() == RandevuDurumu.IPTAL) {
            throw new CakismaException("İptal edilmiş randevu güncellenemez");
        }

        Musteri musteri = musteriService.getir(musteriId);
        yetkiKontrol(musteri, email, admin, "Başkası adına randevu alamazsınız");

        Hizmet hizmet = hizmetService.getir(hizmetId);
        LocalDateTime bitis = baslangic.plusMinutes(hizmet.getSureDk());

        if (randevuRepository.existsByIdNotAndBaslangicLessThanAndBitisGreaterThanAndDurumNot(
                id, bitis, baslangic, RandevuDurumu.IPTAL)) {
            throw new CakismaException("Bu saat aralığında başka bir randevu var");
        }

        mevcut.setMusteri(musteri);
        mevcut.setHizmet(hizmet);
        mevcut.setBaslangic(baslangic);
        mevcut.setBitis(bitis);
        return randevuRepository.save(mevcut);
    }

    public Randevu iptalEt(long id, String email, boolean admin) {
        Randevu randevu = getir(id);

        yetkiKontrol(randevu.getMusteri(), email, admin, "Bu randevu size ait değil");

        if (randevu.getDurum() == RandevuDurumu.IPTAL) {
            throw new CakismaException("Randevu zaten iptal edilmiş");
        }
        randevu.setDurum(RandevuDurumu.IPTAL);
        return randevuRepository.save(randevu);
    }

    public Page<Randevu> listele(Pageable pageable) {
        return randevuRepository.findAll(pageable);
    }

    public Page<Randevu> musteriyeGoreListele(Long musteriId, Pageable pageable) {
        return randevuRepository.findByMusteriId(musteriId, pageable);
    }

    private void yetkiKontrol(Musteri sahip, String email, boolean admin, String mesaj) {
        if (!admin && !sahip.getEmail().equals(email)) {
            throw new YetkisizIslemException(mesaj);
        }
    }
}
