package ma.enset.banking.transfer.query;

import ma.enset.banking.common.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository du modele de lecture des virements.
 */
public interface TransferRepository extends JpaRepository<TransferEntity, String> {

    @Query("""
            select t from TransferEntity t
            where (:status is null or t.status = :status)
              and (:beneficiaryId is null or t.beneficiaryId = :beneficiaryId)
            order by t.createdAt desc
            """)
    List<TransferEntity> search(@Param("status") TransferStatus status,
                                @Param("beneficiaryId") String beneficiaryId);

    List<TransferEntity> findByBeneficiaryIdOrderByCreatedAtDesc(String beneficiaryId);

    long countByStatus(TransferStatus status);
}
