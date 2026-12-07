package toubani.badr.beneficiary.query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import toubani.badr.beneficiary.query.entity.Beneficiary;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {

    List<Beneficiary> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrRibContaining(String nom, String prenom, String rib);
}
