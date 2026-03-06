# Kafka + Redis 학습일지 (5일차)

Created Date: February 27, 2026
Multi-select: Kafka, Redis

# 1. Kafka 신뢰성 필기

## 1.1 Replication 구조 메모

- Partition은 **Leader/Follower** 구조로 복제된다.
- Leader만 읽기/쓰기 가능하며, Follower는 복제본 역할을 한다.
- ISR에 포함된 복제본만 **정상 상태**로 인정된다.

## 1.2 메시지 보장 수준

- at-most-once: 중복 없이 처리되지만 **유실 가능**
- at-least-once: 유실은 없지만 **중복 가능**
- exactly-once: 중복·유실 모두 방지 (설정 및 구현 복잡)

## 1.3 운영 중 실수 메모

- acks 설정에 따라 처리 신뢰성이 달라진다.
- acks=all은 안정적이지만 지연이 늘어날 수 있다.

---

# 2. Redis 캐시 전략 필기

## 2.1 Cache Aside 패턴

- 요청 시 캐시에 없으면 DB 조회 후 Redis에 저장
- 캐시 무효화 시점 관리가 중요하다

## 2.2 TTL 관리

- TTL 설정을 통해 **데이터 만료**를 자동화 가능
- TTL이 짧으면 캐시 미스 증가, 길면 최신성 저하

## 2.3 Redis 큐 활용

- List 기반 LPUSH/BRPOP으로 큐 구성 가능
- 단순하지만 대규모 처리에는 한계가 있음

---

# 3. 학습 정리 포인트

1. Kafka의 보장 수준은 성능과 안정성의 트레이드오프다.
2. Redis는 TTL 설정이 핵심이며, 캐시 일관성 전략을 함께 설계해야 한다.
3. 운영 설정(acks, retries 등)을 문서화해두는 것이 중요하다.
