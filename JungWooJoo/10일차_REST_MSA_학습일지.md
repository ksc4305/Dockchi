# REST API + MSA 학습일지 (10일차)

Created Date: March 4, 2026
Multi-select: REST API, MSA

# 1. REST 성능/품질 필기

## 1.1 캐싱

- ETag/If-None-Match로 조건부 요청 처리
- CDN/Reverse Proxy 활용 시 응답 속도 개선

## 1.2 문서화

- OpenAPI 기반 문서 자동화
- 문서가 최신 상태를 유지해야 협업 가능

## 1.3 에러 처리

- 공통 에러 코드 정의
- 일관된 메시지가 디버깅 효율을 높인다

---

# 2. MSA 설계 포인트 필기

## 2.1 서비스 경계 설정

- 비즈니스 도메인 단위로 분리
- 너무 세분화하면 운영 난이도 증가

## 2.2 장애 격리

- Circuit Breaker로 연쇄 장애 차단
- Bulkhead 패턴으로 리소스 분리

---

# 3. 학습 정리 포인트

1. REST API는 캐싱과 문서화가 품질을 좌우한다.
2. MSA는 경계 설정과 장애 격리가 핵심이다.
3. 운영 관점에서는 모니터링과 알림 체계가 필수다.
