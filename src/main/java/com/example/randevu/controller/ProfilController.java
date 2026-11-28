package com.example.randevu.controller;

import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@RestController
public class ProfilController {

    @GetMapping("/profil")
    public Map<String, Object> profil(Authentication kimlik) {
        return Map.of(
                "email", kimlik.getName(),
                "roller", kimlik.getAuthorities().toString());
    }

}