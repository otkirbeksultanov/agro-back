package com.internal.agro.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.internal.agro.entity.farmer.FarmerProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerProfileDto {

    private Long id;
    private String userId;

    private String officialContactFio;
    private String farmName;

    private String contactEmail;
    private String contactPhone;

    private FarmerProfile.LegalStatus legalStatus;

    private String iinBin;
    private String farmAddress;
    private AddressDto address;

    private String bankName;
    private String ibanNumber;

    @JsonIgnore
    private MultipartFile regCertificateFile;

    @JsonIgnore
    private MultipartFile idDocumentFile;

    @JsonIgnore
    private List<MultipartFile> qualityDocsFiles;

    private String regCertificatePath;
    private String idDocumentPath;
    private List<String> qualityDocsPath;

    private boolean isVerified;
    private FarmerProfile.VerificationStatus verificationStatus;

    private String description;
    private String avatarUrl;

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
    private List<String> gallery;

    private Long followersCount;
    private Long reviewsCount;
    private Long productsCount;
    private Double rating;
    private String memberSince;
}
