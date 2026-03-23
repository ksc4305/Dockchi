package com.duckchi.core.domain.user.service;

import com.duckchi.core.domain.user.dto.response.UserProfileDetailResponse;

public interface UserProfileService {

    UserProfileDetailResponse getProfileDetail(Long userId);
}
