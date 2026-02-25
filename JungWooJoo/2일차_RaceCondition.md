# Race Condition

Created Date: February 25, 2026
Multi-select: 스레드, 정합성

# 1. Race Condition

## Race Condition

> 여러 스레드가 **같은 공유 자원**에 동시에 접근해서
> 
> 
> 실행 순서에 따라 결과가 달라지는 현상
> 

핵심은:

- **공유 자원**
- **동시에 접근**
- **결과가 예측 불가**

```
intcount=0;

ThreadA:count++
ThreadB:count++
```

예상 값 = 2

하지만 실제로는 이렇게 동작:

```
1. Thread A가 count 읽음 (0)
2. Thread B가 count 읽음 (0)
3. Thread A가 1로 저장
4. Thread B가 1로 저장
```

최종 값 = 1

→ 이게 **Race Condition**

- 이런 결과가 나오는 이유
- count++ 의 단계
    1. 메모리에서 읽기
    2. +1 연산
    3. 메모리에 쓰기
    
    → 이 과정에서 다른 스레드가 끼어들 수 있음 
    

## 실무 예시 (Kafka와 연결)

### 상황

- Kafka Consumer concurrency=3
- 같은 DB 레코드를 동시에 수정

```
balance=balance-100;
```

Thread A:

- balance 읽음 → 1000

Thread B:

- balance 읽음 → 1000

각자 -100 후 저장

최종 balance = 900

(원래는 800이어야 함)

👉 돈이 사라짐.

이게 금융에서 제일 위험한 상황

## Race Condition이 생기기 위한 조건

- 공유 자원이 존재
- 최소 2개 이상의 스레드
- 동시에 읽기/쓰기 발생
- 실행 순서가 보장되지 않음

## Race Condition의 해결 방법

### 1. synchronized

```java
synchronized(this) {
count++;
}
```

한 번에 한 스레드만 들어올 수 있음.

단점:

- 성능 저하
- 병렬성 감소

---

### 2. Atomic 변수

```java
AtomicIntegercount=newAtomicInteger(0);
count.incrementAndGet();
```

내부적으로 CAS(compare-and-swap) 사용.

---

### 3. DB 레벨 락

- SELECT FOR UPDATE
- Optimistic Lock (@Version)
- Pessimistic Lock

---

### 4. 분산 락 (Redis 등)

여러 서버에서 동시 접근할 때 필요.

---

### 5. Kafka 설계로 해결

가장 좋은 방법은:

> 같은 key는 같은 partition으로 보내기
> 

Kafka는:

- 한 파티션은 한 스레드가 처리

즉:

- key 기반 파티셔닝
- 순서 보장

→ 이게 Kafka에서 Race Condition 줄이는 핵심 설계 포인트

## Race Condition vs Deadlock 차이

| Race Condition | Deadlock |
| --- | --- |
| 결과가 예측 불가 | 서로 기다리다 멈춤 |
| 동시 수정 문제 | 락 충돌 문제 |

## Kafka 설계에서 RaceCondition 관련 중요한 부분

### 잘못된 설계

- 파티션 5개
- key 없이 랜덤 분배
- 같은 도메인 객체가 여러 파티션에 흩어짐

→ 동시에 수정 → Race Condition 발생

### 올바른 설계

- key = 도메인 식별자
- 동일 key → 동일 파티션
- 순서 보장

# 2. 동시성 제어

## 비관적 락 (Pessimistic Lock)

> “다른 주체가 건드릴 가능성이 높다”라고 가정하고
> 
> 
> **처음부터 잠궈버리는 방식**
> 

---

### 동작 방식

DB에서:

```sql
SELECT * FROM account WHERE id=1 FOR UPDATE;
```

이 순간:

- 해당 row는 잠김
- 다른 트랜잭션은 접근 못함
- 먼저 끝난 트랜잭션만 수정 가능

---

### 특징

- 충돌 발생 자체를 막음
- 안전하지만 느림
- 락 대기 시간 발생
- 데드락 위험 있음

---

### 그림으로 이해

```
Thread A: SELECT ... FOR UPDATE  ← 잠금 획득
Thread B: SELECT ... FOR UPDATE  ← 대기
```

---

### 장점

- 데이터 무결성 강함
- 금융, 재고, 잔액 계산에 안정적

### 단점

- 성능 저하
- 락 대기 증가
- 데드락 위험

## 낙관적 락 (Optimistic Lock)

> “충돌은 잘 안 난다”라고 가정하고
> 
> 
> 수정할 때만 충돌 여부를 검사
> 

---

### 핵심 개념: Version 필드

```
@Version
privateLongversion;
```

DB 테이블에:

```
id | balance | version
1  | 1000    | 1
```

---

### 동작 방식

1. A, B가 동시에 조회 (version=1)
2. A가 수정 → version=2
3. B가 수정 시도 → version=1이라 충돌 발생
4. 예외 발생 (OptimisticLockException)

---

### 특징

- 락을 안 잡음
- 충돌 시 예외 발생
- 성능 좋음
- 충돌 많으면 재시도 비용 증가

| 구분 | Pessimistic | Optimistic |
| --- | --- | --- |
| 락 시점 | 처음부터 | 수정 시점 |
| 성능 | 느림 | 빠름 |
| 충돌 처리 | 대기 | 예외 |
| 데드락 | 가능 | 없음 |
| 추천 상황 | 충돌 많음 | 충돌 적음 |

## Spring JPA에서 사용법

### Pessimistic

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
```

---

### Optimistic

```java
@Version
privateLongversion;
```

자동으로 **version** 증가.

## 주의해야 할 점

### 락은 최소화하는 게 좋다

- 락이 많으면 성능 떨어짐
- 확장성 떨어짐

### Kafka는?

- 파티션 기반으로 순서를 보장해서
- 락 사용을 줄이는 설계가 가능

# 3. Kafka와 DB Lock 동시 사용 시 문제점

Kafka는 비동기 + 재처리 가능 구조고,

DB 락은 동시성 제어를 위한 동기적 장치

이 둘을 잘못 섞으면 **교착, 지연 폭증, 중복 처리, 무한 재시도** 같은 문제가 생김

---

## 문제 ①: Consumer가 DB 락 때문에 멈춤 → Lag 폭증

### 상황

- Kafka Consumer가 메시지 처리
- 처리 중 `SELECT ... FOR UPDATE` 실행 (Pessimistic Lock)
- 다른 트랜잭션이 이미 락 보유

```
Thread A → DB row lock 보유
Thread B (Kafka Consumer) → 락 대기
```

### 결과

- Consumer 스레드가 멈춤
- 해당 파티션 처리가 멈춤
- Lag 증가
- 처리 지연
- 재시도 폭증 가능

👉 Kafka는 메시지를 계속 밀어넣는데

Consumer는 DB 락 때문에 못 움직임.

---

## 문제 ②: Deadlock + Kafka 재시도 = 폭발

### 상황

두 Consumer가 서로 다른 row를 잠금:

```
Thread A: row 1 잠금 → row 2 요청
Thread B: row 2 잠금 → row 1 요청
```

→ Deadlock 발생

→ DB가 한 쪽 롤백

Kafka는 어떻게 하냐?

- 메시지 처리 실패
- 재시도
- 또 Deadlock
- 또 재시도

👉 무한 반복 가능

---

## 문제 ③: DB 롤백 + Kafka offset 커밋 타이밍 문제

### 상황

1. Kafka 메시지 받음
2. DB 트랜잭션 시작
3. 일부 로직 실행
4. 예외 발생
5. 롤백

만약 offset이 이미 커밋됐다면?

→ 메시지는 다시 안 옴

→ 데이터 유실

반대로 offset을 안 커밋하면?

→ 재처리

→ 중복 처리 가능

👉 이게 Kafka에서 “멱등성”이 중요한 이유

---

## 문제 ④: 락이 오래 걸리면 스레드 고갈

Kafka Consumer concurrency=3인데

- 3개 스레드가 모두 DB 락 대기
- 더 이상 처리 불가

서버는 살아있지만

실질적으로 멈춘 상태.

---

## 문제 ⑤: 분산 환경에서 락 불일치

MSA 환경에서:

- 서비스 A가 DB 락 사용
- 서비스 B도 같은 DB 접근
- Kafka 메시지로 동시에 트리거

→ 서로 예상 못한 순서로 실행

→ 충돌 발생

---

---

## 해결 전략

---

### 1. 파티션 키 설계로 락 최소화

가장 좋은 방법:

> 같은 도메인 키는 같은 파티션으로 보내기
> 

그럼:

- 한 파티션은 한 스레드만 처리
- 같은 객체 동시 수정 안 발생
- DB 락 필요성 줄어듦

---

### 2. Optimistic Lock 선호

Pessimistic 대신:

- @Version 기반 낙관적 락
- 충돌 시 예외
- 재시도 로직으로 해결

→ DB 대기 줄어듦

---

### 3. 짧은 트랜잭션 유지

Kafka Consumer에서:

❌ 외부 API 호출 후 DB 커밋

❌ 긴 로직 처리

→ 락 오래 유지

✔ DB 작업 최소화

✔ 빠르게 커밋

---

### 4. 멱등성 구현

중복 메시지 대비 필수.

---

### 5. Retry 정책 제한

- 무한 재시도 금지
- DLQ 분리

---

## 실무에서 권장 패턴

### ❌ 나쁜 구조

```
Kafka Consumer
  → Pessimistic Lock
  → 외부 API 호출
  → DB 업데이트
  → 커밋
```

락을 오래 잡고 있음.

---

### ✅ 좋은 구조

```
Kafka Consumer
  → DB 조회
  → 빠르게 상태 변경
  → 커밋
  → 외부 처리 분리
```

또는

```
Key 기반 파티셔닝으로 충돌 자체를 제거
```

---

## 면접에서 말하면 좋은 포인트

> Kafka와 DB 락을 함께 사용할 경우, Consumer 지연과 Deadlock, 재시도 폭증 문제가 발생할 수 있습니다. 따라서 파티션 키 설계를 통해 동시 수정 자체를 줄이고, 낙관적 락과 멱등성을 활용하는 것이 확장성과 안정성 측면에서 더 바람직합니다.
> 

---

# 4. 멱등성 보장 & Outbox 패턴

Kafka + DB를 같이 쓸 때 가장 큰 문제는:

> **DB에는 저장됐는데 이벤트는 못 보냈다**
> 
> 
> 또는
> 
> **이벤트는 보냈는데 DB는 롤백됐다**
> 

---

## 기본 문제 상황

### ❌ 일반적인 코드

```
saveOrderToDB(order);
kafkaTemplate.send("order.created",order);
```

### 문제 시나리오 1

1. DB 저장 성공
2. Kafka 전송 실패 (네트워크 문제)
3. 예외 발생

→ DB에는 데이터 있음

→ 이벤트는 없음

→ 다른 서비스는 이 사실 모름

👉 **데이터 불일치**

---

### 문제 시나리오 2

1. Kafka 전송 성공
2. DB 저장 실패 (롤백)

→ 이벤트는 퍼짐

→ 실제 데이터는 없음

→ 다른 서비스는 잘못된 정보 기반 처리

👉 **심각한 문제**

---

> Distributed Transaction Problem
> 

DB 트랜잭션과 Kafka는

서로 다른 시스템이라 **원자성 보장이 안 됨**

---

Kafka는 Producer Transaction 기능이 있음.

하지만:

- DB와 Kafka를 하나의 트랜잭션으로 묶을 수 없음
- 2PC(2-Phase Commit)는 복잡하고 성능 저하
- 실무에서는 거의 안 씀
- 그래서 Outbox 패턴을 씀

---

## Outbox 패턴이란?

> DB 트랜잭션 안에 “**이벤트**”도 같이 저장해버리는 방식
> 

---

### 구조

- 기존 방식

```
DB 저장
Kafka 전송
```

- Outbox 방식

```
DB 저장
Outbox 테이블에 이벤트 저장
(같은 트랜잭션)

→ 별도 프로세스가 Outbox 읽어서 Kafka 전송
```

---

## 동작 과정

### 1단계

하나의 DB 트랜잭션 안에서:

```sql
INSERT INTO orders ...
INSERT INTO outbox ...
COMMIT
```

→ 둘 중 하나라도 실패하면 롤백

👉 **원자성 보장**

---

### 2단계

Outbox Poller가:

```sql
SELECT * FROM outbox WHERE status='NEW'
```

읽어서 Kafka로 전송

전송 성공하면:

```sql
UPDATE outbox SET status='SENT'
```

---

## 이 방식이 안전한 이유

### 상황 1: Kafka 전송 실패

- 이벤트는 DB에 남아있음
- 다음 poll에서 다시 시도

### 상황 2: 서버 죽음

- DB에는 이벤트 존재
- 재시작 후 다시 읽어서 전송

👉 유실 없음

---

```
[Service]

1. DB 트랜잭션
   ├ orders 테이블 저장
   └ outbox 테이블 저장
   → commit

2. Outbox Worker
   ├ outbox 조회
   ├ Kafka 전송
   └ 상태 업데이트
```

---

## Kafka + 트랜잭션 + Outbox를 같이 쓰는 이유

- 데이터 유실 방지
- DB와 이벤트 일관성 유지
- 장애 복구 가능
- 재처리 가능
- Exactly-once에 가까운 구조 구현 가능

---

## Kafka Consumer와 연결

Consumer도:

- DB 업데이트
- offset 커밋

이 순서가 중요함.

보통:

```
1. DB 작업 성공
2. offset commit
```

그리고 **멱등성** 구현.

---

---

## 요약

> DB 트랜잭션과 Kafka 전송은 원자적으로 묶을 수 없기 때문에, Outbox 패턴을 통해 DB 내에 이벤트를 함께 저장하고, 별도 프로세스로 Kafka에 발행함으로써 데이터 일관성과 신뢰성을 확보합니다.
> 

---

## Outbox 구현 방식

### Polling 방식

- 주기적으로 outbox 조회

### CDC 방식 (Debezium)

- DB 변경 로그를 읽어 Kafka로 자동 발행

---

## 핵심 요약

Kafka + DB를 같이 쓸 때:

| 문제 | Outbox 해결 |
| --- | --- |
| DB 성공, Kafka 실패 | 재전송 가능 |
| Kafka 성공, DB 실패 | 트랜잭션으로 방지 |
| 서버 다운 | DB에 이벤트 남음 |
| 데이터 유실 | 없음 |

---

> 분산 시스템에서는
> 
> 
> "완벽한 트랜잭션"을 만들려 하지 말고
> 
> "재처리 가능한 구조"를 설계해야 함
> 

Outbox는 그 대표적인 설계 패턴.

---