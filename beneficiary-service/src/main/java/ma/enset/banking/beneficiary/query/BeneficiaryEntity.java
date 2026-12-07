package ma.enset.banking.beneficiary.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import ma.enset.banking.common.enums.PersonType;

import java.time.Instant;

/**
 * Modele de lecture (projection JPA) d'un beneficiaire.
 * Cette table est alimentee uniquement par les evenements : elle n'est jamais
 * ecrite par la partie commande (separation CQRS).
 */
@Entity
@Table(name = "beneficiary_view", indexes = {
        @Index(name = "idx_beneficiary_rib", columnList = "rib", unique = true)
})
public class BeneficiaryEntity {

    @Id
    @Column(length = 36, nullable = false)
    private String id;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 24, unique = true)
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_personne", nullable = false, length = 20)
    private PersonType typePersonne;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    protected BeneficiaryEntity() {
    }

    public BeneficiaryEntity(String id, String nom, String prenom, String rib,
                             PersonType typePersonne, Instant createdAt) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public void update(String nom, String prenom, String rib, PersonType typePersonne, Instant updatedAt) {
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getRib() {
        return rib;
    }

    public PersonType getTypePersonne() {
        return typePersonne;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
