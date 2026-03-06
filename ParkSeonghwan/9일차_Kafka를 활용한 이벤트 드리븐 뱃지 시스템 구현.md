# 9일차: 뱃지 획득 로직 구현 및 중복 획득 방지 방안

## 1. 학습 배경 (Why)
- [cite_start]**상황:** XP 기반의 레벨링이 아닌, 특정 조건(예: 24시간 내 정산 10회 = '번개 정산러') 달성 시 뱃지를 획득하는 시스템 구현[cite: 141, 169].
- **목표:** Pay 서버에서 전송한 정산 완료 이벤트를 Insight 서버가 받아 뱃지 획득 여부를 판단하고 저장.

## 2. 기술적 고민과 해결
- [cite_start]**중복 획득 방지:** "동일 뱃지 중복 획득 불가" 규칙(GAME-01)을 지키기 위해, `UserBadge` 매핑 테이블 생성 전 해당 유저가 이미 뱃지를 보유하고 있는지 검증하는 로직 추가[cite: 141].
- [cite_start]**Kafka Consumer 구현:** `@KafkaListener`를 사용하여 이벤트를 수신하고, 이벤트 내역(정산 소요 시간, 총무 역할 여부 등)을 파싱하여 조건 검사[cite: 141].

## 3. 핵심 적용 코드
```java
@Service
@RequiredArgsConstructor
public class BadgeService {
    private final UserBadgeRepository userBadgeRepository;
    private final NotificationClient notificationClient; // FCM 알림용 FeignClient

    @KafkaListener(topics = "settlement-complete-topic", groupId = "insight-group")
    public void consumeSettlementEvent(SettlementEventDto event) {
        Long userId = event.getUserId();
        
        // 조건 1: 번개 정산러 (24시간 내 정산) 판단
        if (event.getCompletionTimeHours() <= 24) {
            checkAndGrantBadge(userId, BadgeType.LIGHTNING_SETTLER);
        }
        
        // 조건 2: 총무왕 (정산 요청자) 판단
        if (event.isRequester()) {
            checkAndGrantBadge(userId, BadgeType.MANAGER_KING);
        }
    }

    private void checkAndGrantBadge(Long userId, BadgeType badgeType) {
        if (!userBadgeRepository.existsByUserIdAndBadgeType(userId, badgeType)) {
            userBadgeRepository.save(new UserBadge(userId, badgeType));
            // 푸시 알림 비동기 발송
            notificationClient.sendBadgeAcquisitionPush(userId, badgeType.getName());
        }
    }
}