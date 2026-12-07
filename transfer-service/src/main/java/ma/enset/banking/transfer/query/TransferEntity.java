package ma.enset.banking.transfer.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import ma.enset.banking.common.enums.TransferStatus;
import ma.enset.banking.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Modele de lecture (projection JPA) d'un virement, alimente par les evenements.
 */
@Entity
@Table(name = "transfer_view", indexes = {
        @Index(name = "idx_transfer_beneficiary", columnList = "beneficiary_id"),
        @Index(name = "idx_transfer_status", columnList = "status")
})
public class TransferEntity {

    @Id
    @Column(length = 36, nullable = false)
    private String id;

    @Column(name = "beneficiary_id", nullable = false, length = 36)
    private String beneficiaryId;

    @Column(name = "source_rib", nullable = false, length = 24)
    private String sourceRib;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal montant;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferStatus status;

    @Column(name = "motif_rejet", length = 255)
    private String motifRejet;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    protected TransferEntity() {
    }

    public TransferEntity(String id, String beneficiaryId, String sourceRib, BigDecimal montant,
                          String description, LocalDate date, TransferType type, Instant createdAt) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.montant = montant;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = TransferStatus.PENDING;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public void changeStatus(TransferStatus status, String motifRejet, Instant updatedAt) {
        this.status = status;
        this.motifRejet = motifRejet;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getSourceRib() {
        return sourceRib;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public TransferType getType() {
        return type;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
