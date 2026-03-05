# 4일차: Spring Boot에서 Kafka Producer/Consumer 구현

## 1. 학습 목표
- 어제 학습한 Kafka 이론을 바탕으로, 실제 Spring Boot 프로젝트에서 '정산 완료' 이벤트를 발행하고 소비하는 코드를 구현한다.

## 2. 환경 설정 (application.yml)
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: notification-group
      auto-offset-reset: earliest
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer
```

## 3. Producer (이벤트 발행 - 정산 서비스)
KafkaTemplate을 사용하여 비동기로 메시지 전송.      

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void completePayment(Long paymentId) {
        // ... 결제 핵심 로직 수행 ...
        
        // 결제 완료 이벤트 발행 (토픽: payment_topic)
        kafkaTemplate.send("payment_topic", "Payment Completed: " + paymentId);
    }
}

## 4. Consumer (이벤트 소비 - 알림 서비스)
@KafkaListener를 사용하여 메시지를 실시간으로 수신.
@Service
public class NotificationService {

    @KafkaListener(topics = "payment_topic", groupId = "notification-group")
    public void consume(String message) {
        System.out.println("알림 발송 시작: " + message);
        // ... FCM 푸시 알림 발송 로직 ...
    }
}

