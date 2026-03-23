package com.duckchi.core.domain.user.service;

import com.duckchi.core.domain.account.entity.UserAccount;
import com.duckchi.core.domain.account.repository.UserAccountRepository;
import com.duckchi.core.domain.account.type.AccountStatus;
import com.duckchi.core.domain.user.dto.request.UserProfileEditRequest;
import com.duckchi.core.domain.user.dto.response.UserProfileDetailResponse;
import com.duckchi.core.domain.user.entity.User;
import com.duckchi.core.domain.user.repository.UserRepository;
import com.duckchi.core.global.error.CustomException;
import com.duckchi.core.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserProfileServiceImpl implements UserProfileService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;

    @Override
    public UserProfileDetailResponse getProfileDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        List<UserAccount> accounts = userAccountRepository.findAllByUserIdAndStatusAndDeletedAtIsNull(userId, AccountStatus.VERIFIED);

        List<UserProfileDetailResponse.AccountSummary> accountSummaries = accounts.stream()
                .map(account -> UserProfileDetailResponse.AccountSummary.builder()
                        .accountId(account.getId())
                        .bankCode(account.getBankCode())
                        .bankName(account.getBankName())
                        .accountNumber(account.getAccountNumber())
                        .registeredAt(account.getRegisteredAt())
                        .build())
                .toList();

        return UserProfileDetailResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .tag(user.getTag())
                .transferLimit(user.getTransferLimit())
                .profileImageUrl(user.getProfileImageUrl())
                .createdAt(user.getCreatedAt())
                .accounts(accountSummaries)
                .badges(Collections.emptyList())
                .build();
    }

    @Override
    @Transactional
    public void editTransferLimit(Long userId, UserProfileEditRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        user.updateTransferLimit(request.getTransferLimit());
    }
}
