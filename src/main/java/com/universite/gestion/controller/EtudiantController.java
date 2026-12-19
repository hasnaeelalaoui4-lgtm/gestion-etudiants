package com.universite.gestion.controller;

import com.universite.gestion.model.Etudiant;
import com.universite.gestion.service.EtudiantService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService service;

    public EtudiantController(EtudiantService service) {
        this.service = service;
    }

    // READ : afficher tous les étudiants
    @GetMapping
    public List<Etudiant> lister() {
        return service.lister();
    }

    // READ : afficher un étudiant par son identifiant
    @GetMapping("/{id}")
    public ResponseEntity<Etudiant> chercher(@PathVariable Long id) {
        return service.chercher(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREATE : ajouter un étudiant (400 si invalide, 409 si email déjà utilisé)
    @PostMapping
    public ResponseEntity<Etudiant> ajouter(@Valid @RequestBody Etudiant etudiant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(etudiant));
    }

    // UPDATE : modifier un étudiant
    @PutMapping("/{id}")
    public Etudiant modifier(@PathVariable Long id, @Valid @RequestBody Etudiant etudiant) {
        return service.modifier(id, etudiant);
    }

    // DELETE : supprimer un étudiant
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
