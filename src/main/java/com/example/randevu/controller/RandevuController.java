package com.example.randevu.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.randevu.dto.RandevuRequest;
import com.example.randevu.dto.RandevuResponse;
import com.example.randevu.entity.Randevu;
import com.example.randevu.mapper.RandevuMapper;
import com.example.randevu.service.RandevuService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/randevular")
@RequiredArgsConstructor
public class RandevuController {
    private final RandevuService randevuService;
    private final RandevuMapper randevuMapper;

    @PostMapping
    public RandevuResponse kaydet(@Valid @RequestBody RandevuRequest request, Authentication kimlik) {
        Randevu randevu = randevuService.kaydet(
                request.musteriId(),
                request.hizmetId(),
                request.baslangic(),
                kimlik.getName(),
                adminMi(kimlik));
        return randevuMapper.toResponse(randevu);
    }

    @GetMapping("/{id}")
    public RandevuResponse getir(@PathVariable Long id, Authentication kimlik) {
        Randevu randevu = randevuService.getir(id, kimlik.getName(), adminMi(kimlik));
        return randevuMapper.toResponse(randevu);
    }

    @GetMapping
    public Page<RandevuResponse> listele(
            @RequestParam(required = false) Long musteriId,
            @ParameterObject Pageable pageable,
            Authentication kimlik) {
        Page<Randevu> sayfa = randevuService.listele(
                kimlik.getName(), adminMi(kimlik), musteriId, pageable);
        return sayfa.map(randevuMapper::toResponse);
    }

    @PatchMapping("/{id}/iptal")
    public RandevuResponse iptalEt(@PathVariable Long id, Authentication kimlik) {
        Randevu randevu = randevuService.iptalEt(id, kimlik.getName(), adminMi(kimlik));
        return randevuMapper.toResponse(randevu);
    }

    @PutMapping("/{id}")
    public RandevuResponse guncelle(@PathVariable Long id,
            @Valid @RequestBody RandevuRequest request,
            Authentication kimlik) {
        Randevu randevu = randevuService.guncelle(id, request.musteriId(),
                request.hizmetId(), request.baslangic(),
                kimlik.getName(), adminMi(kimlik));
        return randevuMapper.toResponse(randevu);
    }

    private boolean adminMi(Authentication kimlik) {
        return kimlik.getAuthorities().stream()
                .anyMatch(y -> y.getAuthority().equals("ROLE_ADMIN"));
    }
}