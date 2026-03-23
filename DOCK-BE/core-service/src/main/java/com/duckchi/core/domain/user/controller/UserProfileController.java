package com.duckchi.core.domain.user.controller;

import com.duckchi.core.domain.user.dto.response.UserProfileDetailResponse;
import com.duckchi.core.domain.user.service.UserProfileService;
import com.duckchi.core.global.response.ApiResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/profiles")
@Tag(name = "Profile", description = "사용자 프로필 API")
public class UserProfileController {

    private final UserProfileService userProfileService;

    @Operation(summary = "프로필 상세 조회 API", description = "사용자의 프로필, 계좌, 뱃지 정보를 조회합니다.")
    @GetMapping("/detail")
    public ResponseEntity<ApiResponseDto<UserProfileDetailResponse>> getProfileDetail(
            @RequestHeader("X-User-Id") Long userId
    ) {
        UserProfileDetailResponse response = userProfileService.getProfileDetail(userId);
        return ResponseEntity.ok(ApiResponseDto.success(response));
    }
}
