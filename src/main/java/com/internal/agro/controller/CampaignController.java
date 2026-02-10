package com.internal.agro.controller;

import com.internal.agro.request.CreateCampaignRequest;
import com.internal.agro.response.CampaignResponse;
import com.internal.agro.service.CampaignService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("api/v1/campaigns")
@RestController
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @PostMapping
    public ResponseEntity<CampaignResponse> createCampaign(@RequestBody CreateCampaignRequest request) {
        return ResponseEntity.ok(campaignService.createCampaign(request));
    }

    @PostMapping("/marketplace")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CampaignResponse> createMarketplaceCampaign(@RequestBody CreateCampaignRequest request) {
        return ResponseEntity.ok(campaignService.createCampaign(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignResponse> getCampaignById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaignById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CampaignResponse> updateCampaign(
            @PathVariable Long id,
            @RequestBody CreateCampaignRequest request) {
        return ResponseEntity.ok(campaignService.updateCampaign(id, request));
    }

    @GetMapping("/my-campaigns")
    public ResponseEntity<List<CampaignResponse>> getMyCampaigns() {
        return ResponseEntity.ok(campaignService.getMyCampaigns());
    }

    @PostMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        campaignService.deactivateCampaignById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/invitations")
    public ResponseEntity<List<com.internal.agro.response.CampaignInvitationResponse>> getMyInvitations() {
        return ResponseEntity.ok(campaignService.getMyInvitations());
    }

    @PostMapping("/invitations/{id}/respond")
    public ResponseEntity<Void> respondToInvitation(@PathVariable Long id, @RequestParam boolean accept) {
        campaignService.respondToInvitation(id, accept);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<CampaignResponse> getPublicCampaignById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getPublicCampaignById(id));
    }
}
