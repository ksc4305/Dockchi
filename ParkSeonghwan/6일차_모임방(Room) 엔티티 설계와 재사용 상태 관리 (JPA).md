# 6일차: 모임방(Room) 엔티티 설계와 재사용 상태 관리 (JPA)

## 1. 학습 배경 (Why)
- [cite_start]**상황:** 새 기획에 따라 모임방은 일회성이 아니라 '재사용'이 가능해야 하며, 자동이체 동의는 '첫 모임'에서만 수집하고 이후 유지되어야 함[cite: 126, 154].
- **목표:** 모임방(Room)과 참여자(RoomMember) 간의 관계를 매핑하고, 자동이체 동의 상태를 영속적으로 관리하는 JPA 엔티티 구조 설계.

## 2. 기술적 고민과 해결 (JPA Entity Design)
- [cite_start]처음에는 방 생성 시마다 새로운 `Room` 엔티티를 만들려 했으나, "회차별 정산 기록은 독립 보관하되 모임방 자체는 재사용"된다는 비즈니스 룰(BR-08)을 반영하기 위해 구조를 변경함[cite: 154].
- `Room` (모임방 자체) 1 : N `RoomSession` (N차 모임 회차) 구조로 분리하여, 모임이 새로 시작될 때마다 `RoomSession`만 새로 생성되도록 설계.

## 3. 핵심 적용 코드
```java
@Entity
public class RoomMember {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // 자동이체 동의 상태 (기본값: PENDING, 이후 AGREED/REJECTED 로 변경 시 영구 유지)
    @Enumerated(EnumType.STRING)
    private TransferConsentStatus consentStatus; 
    
    // 모임장 여부
    private boolean isLeader;
}