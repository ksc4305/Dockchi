# Kafka + Redis 학습일지 (4일차)

Created Date: February 26, 2026
Multi-select: Kafka, Redis

# 1. Kafka 복습 및 추가 메모

## 1.1 개념 다시 정리

- Kafka는 **분산 커밋 로그** 기반이며, 메시지를 삭제하지 않고 로그 형태로 유지한다.
- **Topic → Partition** 구조로 저장되고, **Partition 내부에서만 순서가 보장**된다.
- Producer는 Key를 통해 **특정 Partition으로 라우팅**할 수 있다.

## 1.2 운영에서 중요한 포인트

- Partition 수는 **처리량과 병렬성**을 결정한다.
- Consumer Group은 **Partition 단위로 배정**되며, 한 Partition을 두 Consumer가 동시에 읽을 수 없다.
- 리밸런싱이 발생하면 **일시적 처리 지연**이 생길 수 있으므로, 잦은 리밸런싱은 피해야 한다.

---

# 2. Redis 개요 및 필기

## 2.1 Redis란?

Redis는 **인메모리 키-값 저장소**로, 빠른 속도 때문에 캐시와 세션 저장에 많이 사용된다.

## 2.2 Redis 특징 정리

- 모든 데이터가 메모리에 올라가므로 **속도가 매우 빠르다**.
- **자료구조**를 지원한다. (String, List, Set, Hash, Sorted Set)
- 단일 스레드 기반이지만, 연산이 가볍고 빠르게 처리된다.

## 2.3 사용 사례 메모

- **캐시**: DB 조회 결과를 Redis에 저장해 재사용
- **세션 스토어**: 로그인 세션 관리
- **간단한 큐**: List로 작업 큐 구현 가능

---

# 3. 학습 정리 포인트

1. Kafka는 Partition이 확장성과 순서 보장의 핵심이다.
2. Redis는 캐시뿐 아니라 자료구조 활용으로 여러 기능을 대체할 수 있다.
3. 운영 시 Kafka 리밸런싱과 Redis 메모리 사용량을 함께 고려해야 한다.
