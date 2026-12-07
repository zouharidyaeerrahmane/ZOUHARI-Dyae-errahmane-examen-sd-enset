package ma.enset.banking.beneficiary.domain.rib;

import ma.enset.banking.common.exception.InvalidRibException;
import ma.enset.banking.common.rib.MoroccanRibValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Service de validation d'un RIB.
 *
 * <p>Dans une architecture cible, ce service appellerait l'API REST du referentiel bancaire
 * (validation du RIB, existence du compte, statut du titulaire). Pour le POC, l'appel est
 * simule par la methode privee {@link #callBankRibValidationApi(String)}.</p>
 */
@Service
public class RibValidationService {

    private static final Logger log = LoggerFactory.getLogger(RibValidationService.class);

    /** Prefixes simulant des RIB rejetes par le service bancaire distant. */
    private static final Set<String> REJECTED_PREFIXES = Set.of("999", "000");

    /**
     * Valide le RIB : format, cle puis reponse du service bancaire simule.
     *
     * @throws InvalidRibException si le RIB est invalide
     */
    public void validate(String rib) {
        if (!MoroccanRibValidator.isValidFormat(rib)) {
            throw new InvalidRibException("Le RIB doit contenir exactement 24 chiffres");
        }
        if (!MoroccanRibValidator.hasValidKey(rib)) {
            throw new InvalidRibException("Cle RIB invalide : le RIB ne respecte pas la regle modulo 97");
        }
        BankRibValidationResponse response = callBankRibValidationApi(rib);
        if (!response.valid()) {
            throw new InvalidRibException("RIB refuse par le service bancaire : " + response.message());
        }
        log.debug("RIB {} valide par le service bancaire (simule)", mask(rib));
    }

    /**
     * Simulation de l'appel REST au service de validation bancaire.
     * Methode privee conformement a l'enonce du POC.
     */
    private BankRibValidationResponse callBankRibValidationApi(String rib) {
        String prefix = rib.substring(0, 3);
        if (REJECTED_PREFIXES.contains(prefix)) {
            return new BankRibValidationResponse(false,
                    "compte inexistant ou bloque (code banque " + prefix + ")");
        }
        return new BankRibValidationResponse(true, "RIB valide");
    }

    private String mask(String rib) {
        return "****" + rib.substring(rib.length() - 4);
    }

    private record BankRibValidationResponse(boolean valid, String message) {
    }
}
