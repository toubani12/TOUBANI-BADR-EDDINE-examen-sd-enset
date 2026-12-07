package toubani.badr.transfer.query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import toubani.badr.common.transfer.TransferStatus;
import toubani.badr.transfer.query.entity.Transfer;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {

    List<Transfer> findAllByOrderByDateDesc();

    List<Transfer> findByStatusOrderByDateDesc(TransferStatus status);

    List<Transfer> findByBeneficiaryIdOrderByDateDesc(String beneficiaryId);
}
