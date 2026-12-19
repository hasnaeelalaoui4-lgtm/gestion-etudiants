package com.universite.gestion.service;

import com.universite.gestion.controller.EmailDejaUtiliseException;
import com.universite.gestion.controller.EtudiantNonTrouveException;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.repository.EtudiantRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class EtudiantService {

    private final EtudiantRepository repository;

    public EtudiantService(EtudiantRepository repository) {
        this.repository = repository;
    }

    public List<Etudiant> lister() {
        return repository.findAll();
    }

    public Optional<Etudiant> chercher(Long id) {
        return repository.findById(id);
    }

    public Etudiant creer(Etudiant etudiant) {
        if (repository.existsByEmail(etudiant.getEmail())) {
            throw new EmailDejaUtiliseException();
        }
        etudiant.setId(null);
        return repository.save(etudiant);
    }

    public Etudiant modifier(Long id, Etudiant donnees) {
        Etudiant etudiant = repository.findById(id).orElseThrow(() -> new EtudiantNonTrouveException(id));
        repository.findByEmail(donnees.getEmail())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> { throw new EmailDejaUtiliseException(); });
        etudiant.setNom(donnees.getNom());
        etudiant.setEmail(donnees.getEmail());
        return repository.save(etudiant);
    }

    public void supprimer(Long id) {
        if (!repository.existsById(id)) {
            throw new EtudiantNonTrouveException(id);
        }
        repository.deleteById(id);
    }
}
