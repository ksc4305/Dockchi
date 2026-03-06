# 10일차: Spring Batch 기반 게이미피케이션(거북이 뱃지) 처리

## 1. 학습 배경 (Why)
- **상황:** '거북이 정산러(48시간 초과 정산 누적)'나 '만년 꼴찌' 같은 페널티성 뱃지는 정산이 완료되는 시점(이벤트 발생)이 아니라, "시간이 지났음에도 행동하지 않은 상태"를 체크해서 부여해야 함[cite: 141].
- **목표:** 실시간 이벤트가 아닌, 주기적으로 DB를 스캔하여 조건에 부합하는 사용자에게 뱃지를 일괄 부여하는 처리 기술(Batch) 습득[cite: 159].

## 2. Spring Batch 도입 및 설계
- **Chunk 지향 처리:** 수만 건의 미납 정산 내역을 한 번에 읽으면 메모리 문제가 발생하므로, `ItemReader`, `ItemProcessor`, `ItemWriter`를 통해 Chunk 단위(예: 500건씩)로 쪼개어 처리.
- **배치 시나리오:** 1. `Reader`: 48시간 이상 미완료된 정산 요청 내역 조회.
  2. `Processor`: 해당 사용자의 누적 미완료 횟수를 확인하여 3회 이상인지 검증[cite: 141].
  3. `Writer`: 조건을 만족하는 사용자에게 '거북이 뱃지'를 일괄 Insert 및 경고 푸시 알림 발송 데이터 적재.

## 3. 핵심 적용 개념
```java
@Bean
public Step turtleBadgeStep() {
    return stepBuilderFactory.get("turtleBadgeStep")
            .<SettlementRequest, UserBadge>chunk(100)
            .reader(overdueSettlementReader()) // 48시간 초과 항목 읽기
            .processor(turtleBadgeProcessor()) // 미완료 누적 3회 검증
            .writer(badgeWriter())             // 뱃지 부여
            .build();
}