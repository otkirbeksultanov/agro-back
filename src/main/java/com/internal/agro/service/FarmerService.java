package com.internal.agro.service;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.request.farmer.FarmerProfileAddressUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileBasicUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileDetailsUpdateRequest;
import org.springframework.web.multipart.MultipartFile;

public interface FarmerService {
    FarmerProfile createProfile();
    FarmerProfile getFarmerProfile();
    FarmerProfile updateBasicInfo(FarmerProfileBasicUpdateRequest dto, MultipartFile avatar);
    FarmerProfile updateDetails(FarmerProfileDetailsUpdateRequest dto);
    FarmerProfile updateAddress(FarmerProfileAddressUpdateRequest dto);
}
