package ma.enset.banking.beneficiary.query;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/**
 * Handler de la requete d'unicite du RIB (cote lecture).
 */
@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public boolean handle(RibExistsQuery query) {
        if (query.excludedBeneficiaryId() == null) {
            return repository.existsByRib(query.rib());
        }
        return repository.existsByRibAndIdNot(query.rib(), query.excludedBeneficiaryId());
    }
}
