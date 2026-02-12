package com.internal.agro.entity.farmer;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "farmer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerProfile extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    @Column(name = "official_contact_fio", nullable = false)
    private String officialContactFio;

    @Column(name = "farm_name", nullable = false, unique = true)
    private String farmName;

    private String contactEmail;

    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "legal_status", nullable = false)
    private LegalStatus legalStatus;

    @Column(name = "iin_bin", nullable = false, length = 12, unique = true)
    private String iinBin;

    @Column(name = "farm_address", nullable = false)
    private String farmAddress;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private com.internal.agro.entity.customer.Address address;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "iban_number", length = 20)
    private String ibanNumber;

    @Column(name = "reg_certificate_path")
    private String regCertificatePath;

    @Column(name = "id_document_path")
    private String idDocumentPath;

    @Column(name = "quality_docs_path")
    private String qualityDocsPath;

    @Column(name = "is_verified", nullable = false)
    private boolean isVerified = false;

    @Column(name = "verification_status")
    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "description")
    private String description;

    private String facebook;
    private String twitter;
    private String linkedin;
    private String instagram;

    private Integer yearsOfExperience;
    private String specialization;
    private String farmSize;
    private String productionVolume;
    private String certification;
    private String workingHours;

    @Column(name = "gallery", length = 2000)
    private String gallery;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum LegalStatus {
        IP, KH, TOO
    }

    public enum VerificationStatus {
        PENDING, APPROVED, REJECTED
    }

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    private String avatarUrl;
}
