package ma.enset.banking.beneficiary.query;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository de la partie lecture (Query model).
 */
public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {

    Optional<BeneficiaryEntity> findByRib(String rib);

    boolean existsByRib(String rib);

    boolean existsByRibAndIdNot(String rib, String id);

    @Query("""
            select b from BeneficiaryEntity b
            where lower(b.nom) like lower(concat('%', :q, '%'))
               or lower(b.prenom) like lower(concat('%', :q, '%'))
               or b.rib like concat('%', :q, '%')
            order by b.nom, b.prenom
            """)
    List<BeneficiaryEntity> search(@Param("q") String q);

    List<BeneficiaryEntity> findAllByOrderByNomAscPrenomAsc();
}
