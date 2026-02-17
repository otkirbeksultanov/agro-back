package com.internal.agro.service.implementations;

import com.internal.agro.dto.ReturnRequestDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderStatus;
import com.internal.agro.entity.order.ReturnReason;
import com.internal.agro.entity.order.ReturnRequest;
import com.internal.agro.entity.order.ReturnStatus;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.mapper.ReturnRequestMapper;
import com.internal.agro.repository.OrderRepository;
import com.internal.agro.repository.ReturnRequestRepository;
import com.internal.agro.service.ReturnRequestService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReturnRequestServiceImpl implements ReturnRequestService {

    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;
    private final MinioService minioService;
    private final SecurityUtils securityUtils;
    private final ReturnRequestMapper returnRequestMapper;

    @Override
    @Transactional
    public ReturnRequestDto createReturnRequest(Long orderId, String reasonType, String description, List<MultipartFile> files) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Order not found"));

        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessException("You are not authorized to create a return request for this order");
        }

        // Check if a return request already exists for this order
        List<ReturnRequest> existingRequests = returnRequestRepository.findAllByOrderId(orderId);
        if (!existingRequests.isEmpty()) {
            throw new BusinessException("A return request already exists for this order");
        }

        ReturnRequest returnRequest = ReturnRequest.builder()
                .order(order)
                .customerProfile(customer)
                .reasonType(ReturnReason.valueOf(reasonType.toUpperCase()))
                .description(description)
                .status(ReturnStatus.PENDING)
                .mediaUrls(new ArrayList<>())
                .build();

        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String url = minioService.uploadFile(file, "returns/" + orderId);
                returnRequest.getMediaUrls().add(url);
            }
        }

        return returnRequestMapper.toDto(returnRequestRepository.save(returnRequest));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReturnRequestDto> getMyReturnRequests() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return returnRequestMapper.toDtoList(returnRequestRepository.findAllByCustomerProfileId(customer.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public ReturnRequestDto getReturnRequestById(Long id) {
        ReturnRequest request = returnRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Return request not found"));
        
        return returnRequestMapper.toDto(request);
    }
}
