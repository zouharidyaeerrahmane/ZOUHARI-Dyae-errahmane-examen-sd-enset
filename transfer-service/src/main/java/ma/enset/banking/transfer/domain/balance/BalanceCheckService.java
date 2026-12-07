package ma.enset.banking.transfer.domain.balance;

import ma.enset.banking.common.exception.BusinessException;
import ma.enset.banking.common.exception.InvalidRibException;
import ma.enset.banking.common.rib.MoroccanRibValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Verification du solde du compte source.
 *
 * <p>Dans le systeme reel, ce service interrogerait l'API du core banking. Pour le POC,
 * la reponse est simulee par la methode privee {@link #callBalanceApi(String)}.</p>
 */
@Service
public class BalanceCheckService {

    private static final Logger log = LoggerFactory.getLogger(BalanceCheckService.class);
    private static final BigDecimal DEFAULT_BALANCE = new BigDecimal("25000.00");
    private static final BigDecimal LOW_BALANCE = new BigDecimal("50.00");

    /**
     * Verifie que le compte source existe et que son solde couvre le montant du virement.
     *
     * @throws InvalidRibException si le RIB est mal forme
     * @throws BusinessException   si le compte est introuvable ou le solde insuffisant
     */
    public void checkSufficientBalance(String sourceRib, BigDecimal amount) {
        if (!MoroccanRibValidator.isValidFormat(sourceRib)) {
            throw new InvalidRibException("Le RIB du compte debite doit contenir exactement 24 chiffres");
        }
        BalanceApiResponse response = callBalanceApi(sourceRib);
        if (!response.accountFound()) {
            throw new BusinessException("Compte source introuvable : " + response.message());
        }
        if (response.balance().compareTo(amount) < 0) {
            throw new BusinessException(String.format(
                    "Solde insuffisant : solde disponible %s DH, montant demande %s DH",
                    response.balance().toPlainString(), amount.toPlainString()));
        }
        log.debug("Solde suffisant pour le RIB {} (solde simule {} DH)",
                mask(sourceRib), response.balance());
    }

    /**
     * Simulation de l'appel REST au core banking (methode privee exigee par le POC).
     */
    private BalanceApiResponse callBalanceApi(String rib) {
        String bankCode = rib.substring(0, 3);
        return switch (bankCode) {
            case "999" -> new BalanceApiResponse(false, BigDecimal.ZERO, "compte inexistant");
            case "777" -> new BalanceApiResponse(true, LOW_BALANCE, "compte a faible solde");
            default -> new BalanceApiResponse(true, DEFAULT_BALANCE, "compte actif");
        };
    }

    private String mask(String rib) {
        return "****" + rib.substring(rib.length() - 4);
    }

    private record BalanceApiResponse(boolean accountFound, BigDecimal balance, String message) {
    }
}
