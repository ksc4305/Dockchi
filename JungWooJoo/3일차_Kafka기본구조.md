# Kafka의 기본 구조

Created Date: February 25, 2026
Multi-select: Kafka, MQ

# 1. Kafka 개요

## 1.1 Kafka란?

Kafka는 대용량 데이터를 처리하기 위한 **분산 이벤트 스트리밍 플랫폼**이다.

메시지 큐와 유사하지만, 본질적으로는 **분산 커밋 로그(Distributed Commit Log)** 구조를 가진 시스템이다.

Kafka는 다음 특징을 가진다.

- **높은 처리량** (High Throughput)
- **수평 확장 가능** (Scalable)
- **내결함성** (Fault Tolerance)
- **재처리 가능** (Replayable Log)

---

# 2. Kafka 전체 아키텍처 구성 요소

Kafka는 다음 구성 요소로 이루어진다.

1. Producer
2. Topic
3. Partition
4. Broker
5. Consumer
6. Consumer Group

---

# 3. Producer

## 3.1 정의

Producer는 Kafka에 **메시지를 발행**(Publish)하는 주체이다.

## 3.2 역할

- 특정 **Topic**에 메시지를 전송
- 메시지에 **Key**를 지정 가능
- **비동기 전송** 가능

## 3.3 특징

- 메시지는 **Topic 단위**로 전송된다.
- **Key**를 지정하면 특정 **Partition**으로 **라우팅**된다.

---

# 4. Topic

## 4.1 정의

Topic은 메시지의 **논리적 분류 단위**이다.

예시:

- order.created
- payment.completed
- user.signup

## 4.2 특징

- Topic은 논리적 개념이다.
- 실제 데이터는 **Partition**에 저장된다.

---

# 5. Partition

## 5.1 정의

Partition은 Kafka의 **물리적 저장 단위**이자 **병렬 처리 단위**이다.

## 5.2 특징

- 하나의 Topic은 **여러 개의 Partition**으로 구성된다.
- 각 Partition은 **append-only 로그 구조**를 가진다.
- 하나의 Partition 내부에서는 **메시지 순서가 보장**된다.

## 5.3 Offset

Offset은 Partition 내에서 **메시지의 위치**를 의미한다.

예시:

Partition 0

- offset 0 → msgA
- offset 1 → msgB
- offset 2 → msgC

Consumer는 “**어디까지 읽었는지**”를 Offset으로 관리한다.

---

# 6. Broker

## 6.1 정의

Broker는 **Kafka 서버 1대**를 의미한다.

## 6.2 특징

- 하나의 Kafka **Cluster**는 **여러 Broker**로 구성된다.
- Partition은 여러 Broker에 **분산 저장**된다.
- 장애 발생 시 다른 Broker가 대체 가능하다.

---

# 7. Replication 구조

## 7.1 Leader / Follower 구조

각 Partition은 다음 구조를 가진다.

- **Leader**: 실제 읽기/쓰기 담당
- **Follower**: Leader의 복제본

Producer와 Consumer는 **Leader와 통신**한다.

## 7.2 ISR (In-Sync Replica)

Leader와 동기화된 **Replica 집합**을 ISR이라고 한다.

Leader가 장애 발생 시 ISR 중 하나가 새로운 Leader가 된다.

---

# 8. Consumer

## 8.1 정의

Consumer는 Kafka로부터 **메시지를 읽는 주체**이다.

## 8.2 특징

- **poll()** 방식으로 메시지를 가져온다.
- Offset을 기반으로 읽기 위치를 관리한다.
- 메시지는 자동 삭제되지 않는다.

---

# 9. Consumer Group

## 9.1 정의

Consumer Group은 **동일한 역할을 수행하는 Consumer들**의 집합이다.

## 9.2 동작 원리

- 하나의 Partition은 같은 **Consumer Group 내에서 하나의 Consumer만** 읽는다.
- Partition 수가 **병렬 처리의 최대 단위**이다.

## 9.3 예시

Topic: order.created

Partition: 3개

Consumer Group A

- Consumer 1 → Partition 0
- Consumer 2 → Partition 1
- Consumer 3 → Partition 2

---

# 10. Kafka의 핵심 설계 개념

## 10.1 Append-Only Log

Kafka는 데이터를 수정하거나 삭제하지 않는다.

메시지는 로그 형태로 계속 추가된다.

## 10.2 Retention Policy

메시지는 일정 기간 또는 일정 크기까지 저장된다.

Retention 정책에 따라 자동 삭제된다.

## 10.3 Key 기반 라우팅

Producer가 Key를 지정하면:

- 동일 Key는 동일 Partition으로 전송된다.
- 해당 Key에 대한 순서가 보장된다.

---

# 11. Kafka 구조 요약

| 구성 요소 | 역할 |
| --- | --- |
| Producer | 메시지 발행 |
| Topic | 메시지 분류 단위 |
| Partition | 물리적 저장 및 병렬 처리 단위 |
| Broker | Kafka 서버 |
| Consumer | 메시지 소비 |
| Consumer Group | 병렬 처리 그룹 |

---

# 12. 학습 정리 포인트

1. Partition은 Kafka의 핵심 구조이다.
2. 순서는 Partition 단위로만 보장된다.
3. Consumer는 Offset으로 읽기 위치를 관리한다.
4. Broker는 분산 저장과 장애 대응을 담당한다.
5. Consumer Group은 병렬 처리를 가능하게 한다.