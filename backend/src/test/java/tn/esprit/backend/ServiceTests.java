package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;
import tn.esprit.backend.service.impl.EquipeServiceImpl;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceTests {

    @Mock EntrepriseRepository entrepriseRepository;
    @Mock EquipeRepository equipeRepository;
    @Mock ProjetRepository projetRepository;
    @Mock ProjetDetailleRepository projetDetailleRepository;

    @InjectMocks EntrepriseServiceImpl entrepriseService;
    @InjectMocks EquipeServiceImpl equipeService;
    @InjectMocks ProjetServiceImpl projetService;
    @InjectMocks ProjetDetailleServiceImpl projetDetailleService;

    @Test
    void entrepriseCrudWorks() {
        Entreprise e = Entreprise.builder().id(1L).nom("ESPRIT").adresse("Ariana").build();
        when(entrepriseRepository.save(any())).thenReturn(e);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findAll()).thenReturn(List.of(e));

        assertEquals("ESPRIT", entrepriseService.addEntreprise(e).getNom());
        assertEquals("ESPRIT", entrepriseService.updateEntreprise(e).getNom());
        assertEquals(1L, entrepriseService.getEntrepriseById(1L).getId());
        assertEquals(1, entrepriseService.getAllEntreprises().size());

        entrepriseService.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void equipeCrudAndAssignmentsWork() {
        Entreprise ent = Entreprise.builder().id(10L).nom("TechCorp").adresse("Tunis").build();
        Projet proj = Projet.builder().id(20L).sujet("DevOps").build();
        Equipe eq = Equipe.builder().id(2L).nom("Alpha").specialite("Cloud").projets(new ArrayList<>()).build();

        when(equipeRepository.save(any())).thenReturn(eq);
        when(equipeRepository.findById(2L)).thenReturn(Optional.of(eq));
        when(equipeRepository.findAll()).thenReturn(List.of(eq));
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(List.of(eq));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(ent));
        when(projetRepository.findById(20L)).thenReturn(Optional.of(proj));

        assertEquals("Alpha", equipeService.addEquipe(eq).getNom());
        assertEquals("Alpha", equipeService.updateEquipe(eq).getNom());
        assertNotNull(equipeService.getEquipeById(2L));
        assertEquals(1, equipeService.getAllEquipes().size());
        assertEquals(1, equipeService.getEquipesByEntreprise(10L).size());

        Equipe assignedEnt = equipeService.assignEquipeToEntreprise(2L, 10L);
        assertEquals(ent, assignedEnt.getEntreprise());

        Equipe assignedProj = equipeService.assignEquipeToProjet(2L, 20L);
        assertTrue(assignedProj.getProjets().contains(proj));

        equipeService.deleteEquipe(2L);
        verify(equipeRepository).deleteById(2L);
    }

    @Test
    void projetAndProjetDetailleCrudAndAssignmentWork() {
        Projet p = Projet.builder().id(3L).sujet("CI/CD").build();
        ProjetDetaille pd = ProjetDetaille.builder()
                .id(4L)
                .description("Pipeline")
                .technologie("Jenkins")
                .coutProvisoire(1500.0)
                .dateDebut(LocalDate.of(2026, 12, 1))
                .build();

        when(projetRepository.save(any())).thenReturn(p);
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(projetRepository.findAll()).thenReturn(List.of(p));

        assertEquals("CI/CD", projetService.addProjet(p).getSujet());
        assertEquals("CI/CD", projetService.updateProjet(p).getSujet());
        assertNotNull(projetService.getProjetById(3L));
        assertEquals(1, projetService.getAllProjets().size());
        projetService.deleteProjet(3L);
        verify(projetRepository).deleteById(3L);

        when(projetDetailleRepository.save(any())).thenReturn(pd);
        when(projetDetailleRepository.findById(4L)).thenReturn(Optional.of(pd));
        when(projetDetailleRepository.findAll()).thenReturn(List.of(pd));
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(pd));

        assertEquals("Jenkins", projetDetailleService.addProjetDetaille(pd).getTechnologie());
        assertEquals("Jenkins", projetDetailleService.updateProjetDetaille(pd).getTechnologie());
        assertNotNull(projetDetailleService.getProjetDetailleById(4L));
        assertEquals(1, projetDetailleService.getAllProjetsDetailles().size());
        assertEquals(1, projetDetailleService.getProjetDetaillesByProjet(3L).size());

        ProjetDetaille assigned = projetDetailleService.assignProjetDetailleToProjet(4L, 3L);
        assertEquals(p, assigned.getProjet());

        projetDetailleService.deleteProjetDetaille(4L);
        verify(projetDetailleRepository).deleteById(4L);
    }
}
