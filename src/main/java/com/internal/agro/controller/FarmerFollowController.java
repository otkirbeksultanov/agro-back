package com.internal.agro.controller;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.service.FarmerFollowService;
import com.internal.agro.service.FarmerService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farmers")
@RequiredArgsConstructor
public class FarmerFollowController {

    private final FarmerFollowService followService;
    private final SecurityUtils securityUtils;
    private final FarmerService farmerService;

    @GetMapping("/{id}/info")
    public ResponseEntity<FarmerProfileDto> getFarmerProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.getProfileById(id));
    }

    @PostMapping("/{id}/follow")
    public ResponseEntity<Void> follow(@PathVariable Long id) {
        String userId = securityUtils.getCurrentUserId();
        followService.follow(userId, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/unfollow")
    public ResponseEntity<Void> unfollow(@PathVariable Long id) {
        String userId = securityUtils.getCurrentUserId();
        followService.unfollow(userId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/following-status")
    public ResponseEntity<Boolean> isFollowing(@PathVariable Long id) {
        String userId = securityUtils.getCurrentUserId();
        if (userId == null)
            return ResponseEntity.ok(false);
        return ResponseEntity.ok(followService.isFollowing(userId, id));
    }

    @GetMapping("/{id}/followers-count")
    public ResponseEntity<Long> getFollowersCount(@PathVariable Long id) {
        return ResponseEntity.ok(followService.getFollowersCount(id));
    }
}
