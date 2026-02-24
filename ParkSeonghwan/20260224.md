
### 2일차_다중 서버 환경을 위한 Redis 분산 락(Distributed Lock).md

```markdown
# 2일차: Scale-out 환경을 고려한 Redis 분산 락 (Distributed Lock)

## 1. 학습 배경 (Why)
- **상황:** 서비스가 확장되어 서버를 여러 대(Scale-out)로 늘릴 경우, 1일차에 학습한 DB 락만으로는 DB 부하가 심해질 수 있음. 또한, 선착순 이벤트나 정산 방 입장 등 '돈' 이외의 리소스 경합 처리에 더 가벼운 락이 필요함.
- **목표:** DB 부하를 줄이면서 분산 환경에서도 동시성을 제어할 수 있는 기술 습득.

## 2. 기술 스택: Redis & Redisson
- **Redis:** 인메모리 기반으로 빠른 속도를 보장하여 락 관리에 적합.
- **Redisson:** Redis 클라이언트 라이브러리. `Lettuce`와 달리 **Spin Lock** 방식이 아닌 **Pub/Sub** 방식을 사용하여 Redis 부하를 획기적으로 줄여줌.

## 3. 구현 로직 (AOP 활용)
- 비즈니스 로직에 침투하지 않도록 커스텀 어노테이션(`@DistributedLock`)과 AOP를 활용해 락을 분리함.

```java
@Aspect
@Component
@RequiredArgsConstructor
public class DistributedLockAop {
    private final RedissonClient redissonClient;

    @Around("@annotation(com.example.project.annotation.DistributedLock)")
    public Object lock(ProceedingJoinPoint joinPoint) throws Throwable {
        // 락 키 생성 및 획득 시도
        RLock lock = redissonClient.getLock(key);
        
        try {
            boolean available = lock.tryLock(5, 1, TimeUnit.SECONDS);
            if (!available) throw new LockException("락 획득 실패");
            return joinPoint.proceed();
        } finally {
            lock.unlock(); // 작업 종료 후 반드시 락 해제
        }
    }
}