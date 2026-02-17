package com.internal.agro.controller;

import com.internal.agro.dto.ReturnRequestDto;
import com.internal.agro.service.ReturnRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/returns")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class ReturnRequestController {

    private final ReturnRequestService returnRequestService;

    @PostMapping
    public ResponseEntity<ReturnRequestDto> createReturnRequest(
            @RequestParam Long orderId,
            @RequestParam String reasonType,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) List<MultipartFile> files) {
        return ResponseEntity.ok(returnRequestService.createReturnRequest(orderId, reasonType, description, files));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReturnRequestDto>> getMyReturnRequests() {
        return ResponseEntity.ok(returnRequestService.getMyReturnRequests());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReturnRequestDto> getReturnRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(returnRequestService.getReturnRequestById(id));
    }
}
