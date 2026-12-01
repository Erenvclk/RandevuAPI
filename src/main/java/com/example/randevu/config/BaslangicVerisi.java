package com.example.randevu.config;

import com.example.randevu.entity.Hizmet;
import com.example.randevu.entity.Musteri;
import com.example.randevu.enums.Rol;
import com.example.randevu.repository.HizmetRepository;
import com.example.randevu.repository.MusteriRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class BaslangicVerisi implements CommandLineRunner {

    private final MusteriRepository musteriRepository;
    private final HizmetRepository hizmetRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_EMAIL:admin@randevu.com}")
    private String adminEmail;

    @Value("${ADMIN_SIFRE}")
    private String adminSifre;

    @Override
    public void run(String... args) {
        if (!musteriRepository.existsByEmail(adminEmail)) {
            Musteri admin = new Musteri();
            admin.setAd("Admin");
            admin.setSoyad("Kullanici");
            admin.setTelefon("0000000000");
            admin.setEmail(adminEmail);
            admin.setSifre(passwordEncoder.encode(adminSifre));
            admin.setRol(Rol.ADMIN);
            musteriRepository.save(admin);
        }

        if (hizmetRepository.count() == 0) {
            Hizmet sacKesimi = new Hizmet();
            sacKesimi.setAd("Saç Kesimi");
            sacKesimi.setFiyat(BigDecimal.valueOf(250));
            sacKesimi.setSureDk(30);
            hizmetRepository.save(sacKesimi);

            Hizmet sacBoyama = new Hizmet();
            sacBoyama.setAd("Saç Boyama");
            sacBoyama.setFiyat(BigDecimal.valueOf(700));
            sacBoyama.setSureDk(90);
            hizmetRepository.save(sacBoyama);

            Hizmet sakalTiras = new Hizmet();
            sakalTiras.setAd("Sakal Tıraşı");
            sakalTiras.setFiyat(BigDecimal.valueOf(150));
            sakalTiras.setSureDk(20);
            hizmetRepository.save(sakalTiras);
        }
    }
}