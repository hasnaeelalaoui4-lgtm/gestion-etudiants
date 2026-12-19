package com.universite.gestion.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.universite.gestion.model.Etudiant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class EtudiantRepositoryTest {

    @Autowired
    private EtudiantRepository repository;

    @Test
    void enregistrerUnEtudiantLuiAttribueUnIdentifiant() {
        Etudiant etudiant = repository.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        assertNotNull(etudiant.getId());
        assertEquals(1, repository.count());
    }

    @Test
    void deuxEtudiantsNePeuventPasAvoirLeMemeEmail() {
        repository.saveAndFlush(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(new Etudiant("Autre Nom", "sara@univ.ma")));
    }

    // À faire (Partie 2) : un étudiant supprimé avec deleteById n'apparaît plus dans findAll()
    @Test
    void unEtudiantSupprimeNApparaitPlusDansLaListe() {
        Etudiant sara = repository.saveAndFlush(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        repository.saveAndFlush(new Etudiant("Karim Bennani", "karim@univ.ma"));

        repository.deleteById(sara.getId());
        repository.flush();

        assertEquals(1, repository.findAll().size());
        assertFalse(repository.findAll().stream()
                .anyMatch(e -> e.getId().equals(sara.getId())));
    }
}
