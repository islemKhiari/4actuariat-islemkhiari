
package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    private Entreprise entreprise;

    @BeforeEach
    void setUp() {
        entreprise = Entreprise.builder()
                .id(1L)
                .nom("Esprit")
                .adresse("Tunis")
                .build();
    }

    // Test 1 : Ajouter une entreprise
    @Test
    void testAddEntreprise() {

        when(entrepriseRepository.save(entreprise))
                .thenReturn(entreprise);

        Entreprise result = entrepriseService.addEntreprise(entreprise);

        assertNotNull(result);
        assertEquals("Esprit", result.getNom());
        assertEquals("Tunis", result.getAdresse());

        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    // Test 2 : Modifier une entreprise
    @Test
    void testUpdateEntreprise() {

        when(entrepriseRepository.save(entreprise))
                .thenReturn(entreprise);

        Entreprise result = entrepriseService.updateEntreprise(entreprise);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Esprit", result.getNom());

        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    // Test 3 : Supprimer une entreprise
    @Test
    void testDeleteEntreprise() {

        doNothing().when(entrepriseRepository).deleteById(1L);

        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository, times(1)).deleteById(1L);
    }

    // Test 4 : Récupérer une entreprise par ID
    @Test
    void testGetEntrepriseById() {

        when(entrepriseRepository.findById(1L))
                .thenReturn(Optional.of(entreprise));

        Entreprise result = entrepriseService.getEntrepriseById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Esprit", result.getNom());

        verify(entrepriseRepository, times(1)).findById(1L);
    }

    // Test 5 : Récupérer toutes les entreprises
    @Test
    void testGetAllEntreprises() {

        Entreprise entreprise2 = Entreprise.builder()
                .id(2L)
                .nom("Google")
                .adresse("USA")
                .build();

        List<Entreprise> entreprises =
                Arrays.asList(entreprise, entreprise2);

        when(entrepriseRepository.findAll()).thenReturn(entreprises);

        List<Entreprise> result = entrepriseService.getAllEntreprises();

        assertEquals(2, result.size());
        assertEquals("Esprit", result.get(0).getNom());
        assertEquals("Google", result.get(1).getNom());

        verify(entrepriseRepository, times(1)).findAll();
    }
}
