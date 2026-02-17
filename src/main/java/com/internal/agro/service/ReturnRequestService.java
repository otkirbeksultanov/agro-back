package com.internal.agro.service;

import com.internal.agro.dto.ReturnRequestDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ReturnRequestService {
    ReturnRequestDto createReturnRequest(Long orderId, String reasonType, String description, List<MultipartFile> files);
    List<ReturnRequestDto> getMyReturnRequests();
    ReturnRequestDto getReturnRequestById(Long id);
}
