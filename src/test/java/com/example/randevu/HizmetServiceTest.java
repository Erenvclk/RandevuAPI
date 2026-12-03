package com.example.randevu;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.randevu.entity.Hizmet;
import com.example.randevu.exception.CakismaException;
import com.example.randevu.repository.HizmetRepository;
import com.example.randevu.repository.RandevuRepository;
import com.example.randevu.service.HizmetService;

@ExtendWith(MockitoExtension.class)
class HizmetServiceTest {

    @Mock
    private HizmetRepository hizmetRepository;
    @Mock
    private RandevuRepository randevuRepository;
    @InjectMocks
    private HizmetService hizmetService;

    @Test
    void randevusuOlanHizmetSilinemez() {
        Hizmet hizmet = new Hizmet();
        when(hizmetRepository.findById(1L)).thenReturn(Optional.of(hizmet));
        when(randevuRepository.existsByHizmetId(1L)).thenReturn(true);

        assertThrows(CakismaException.class, () -> hizmetService.sil(1L));

        verify(hizmetRepository, never()).delete(any());
    }

    @Test
    void randevusuOlmayanHizmetSilinir() {
        Hizmet hizmet = new Hizmet();
        when(hizmetRepository.findById(1L)).thenReturn(Optional.of(hizmet));
        when(randevuRepository.existsByHizmetId(1L)).thenReturn(false);

        hizmetService.sil(1L);

        verify(hizmetRepository).delete(hizmet);
    }
}