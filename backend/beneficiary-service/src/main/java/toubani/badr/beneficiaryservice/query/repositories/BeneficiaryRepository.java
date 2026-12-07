package toubani.badr.beneficiaryservice.query.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import toubani.badr.beneficiaryservice.query.entities.Beneficiary;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
    List<Beneficiary> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrRibContaining(
            String nom, String prenom, String rib);
}
