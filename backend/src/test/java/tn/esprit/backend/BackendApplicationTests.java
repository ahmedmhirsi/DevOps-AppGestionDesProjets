package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.backend.controller.EntrepriseController;
import tn.esprit.backend.controller.EquipeController;
import tn.esprit.backend.controller.ProjetController;
import tn.esprit.backend.controller.ProjetDetailleController;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BackendApplicationTests {

    @Autowired
    private EntrepriseController entrepriseController;

    @Autowired
    private EquipeController equipeController;

    @Autowired
    private ProjetController projetController;

    @Autowired
    private ProjetDetailleController projetDetailleController;

    @Test
    void contextLoads() {
        assertNotNull(entrepriseController);
        assertNotNull(equipeController);
        assertNotNull(projetController);
        assertNotNull(projetDetailleController);
    }

    @Test
    void entrepriseCrudAndEquipeAssignmentWork() {
        Entreprise savedEntreprise = entrepriseController.addEntreprise(
                EntrepriseDto.builder().nom("ESPRIT").adresse("Tunis").build());
        assertNotNull(savedEntreprise.getId());
        assertEquals("ESPRIT", entrepriseController.getEntrepriseById(savedEntreprise.getId()).getNom());

        savedEntreprise.setAdresse("Ariana");
        Entreprise updatedEntreprise = entrepriseController.updateEntreprise(
                EntrepriseDto.builder().id(savedEntreprise.getId()).nom("ESPRIT").adresse("Ariana").build());
        assertEquals("Ariana", updatedEntreprise.getAdresse());
        assertFalse(entrepriseController.getAllEntreprises().isEmpty());

        Equipe savedEquipe = equipeController.addEquipe(
                EquipeDto.builder().nom("DevOps").specialite("Cloud").build());
        assertNotNull(savedEquipe.getId());

        Equipe assigned = equipeController.assignEquipeToEntreprise(savedEquipe.getId(), savedEntreprise.getId());
        assertEquals(savedEntreprise.getId(), assigned.getEntreprise().getId());
        assertFalse(equipeController.getEquipesByEntreprise(savedEntreprise.getId()).isEmpty());
        assertFalse(equipeController.getAllEquipes().isEmpty());
    }

    @Test
    void projetAndProjetDetailleWorkflowWork() {
        Projet savedProjet = projetController.addProjet(ProjetDto.builder().sujet("CI/CD Pipeline").build());
        assertNotNull(savedProjet.getId());
        assertEquals("CI/CD Pipeline", projetController.getProjetById(savedProjet.getId()).getSujet());
        assertFalse(projetController.getAllProjets().isEmpty());

        ProjetDetaille savedDetail = projetDetailleController.addProjetDetaille(
                ProjetDetailleDto.builder()
                        .description("SonarQube integration")
                        .technologie("Spring Boot")
                        .coutProvisoire(1500.0)
                        .dateDebut(LocalDate.of(2026, 12, 7))
                        .build());
        assertNotNull(savedDetail.getId());

        ProjetDetaille assigned = projetDetailleController.assignProjetDetailleToProjet(
                savedDetail.getId(), savedProjet.getId());
        assertEquals(savedProjet.getId(), assigned.getProjet().getId());
        assertFalse(projetDetailleController.getProjetDetaillesByProjet(savedProjet.getId()).isEmpty());
        assertFalse(projetDetailleController.getAllProjetsDetailles().isEmpty());
    }
}
