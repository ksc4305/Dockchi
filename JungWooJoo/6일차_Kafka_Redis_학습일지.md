# Kafka + Redis 학습일지 (6일차)

Created Date: February 28, 2026
Multi-select: Kafka, Redis

# 1. Kafka 운영 메모

## 1.1 Partition 설계 기준

- 처리량, Consumer 수, 순서 보장 요구사항을 동시에 고려
- Partition을 너무 많이 만들면 관리 비용 증가

## 1.2 Lag 모니터링

- Consumer Lag는 처리 지연을 확인하는 핵심 지표
- Lag가 지속적으로 증가하면 처리 병목 발생 가능

## 1.3 장애 대응

- Broker 장애 시 Leader가 다른 Broker로 이동
- ISR 범위가 줄어들면 안전성이 떨어진다

---

# 2. Redis 안정성 메모

## 2.1 영속화

- RDB: 스냅샷 방식, 복구 빠르지만 최신 데이터 유실 가능
- AOF: 명령 로그 기록, 데이터 복구는 안정적이나 용량 증가

## 2.2 Replication

- Master-Slave 구조로 장애 대비
- Sentinel로 자동 장애 감지 및 복구 가능

## 2.3 메모리 관리

- maxmemory 정책 설정 필요 (LRU, LFU 등)
- 메모리 부족 시 eviction 정책이 실제 동작을 좌우

---

# 3. 학습 정리 포인트

1. Kafka는 Lag 모니터링과 파티션 설계가 운영 안정성의 핵심이다.
2. Redis는 영속화 방식과 메모리 정책을 같이 설계해야 한다.
3. Redis 장애 대응은 Sentinel/Cluster 구성을 통해 강화 가능하다.
