# Spring File Upload Project

Spring Boot에서 이미지 파일 업로드/다운로드/삭제 기능을 구현하고, 파일 메타데이터를 JPA로 관리하는 프로젝트

## 기술 스택

| 구분 | 기술 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 3.4.5 |
| ORM | Spring Data JPA |
| API 문서 | Springdoc OpenAPI (Swagger UI) |
| Database | H2 (In-Memory) |
| Build Tool | Gradle |

## 프로젝트 구조

```
src/main/java/com/example/fileupload/
├── SpringFileUploadProjectApplication.java               # 애플리케이션 진입점
├── config/
│   └── JpaConfig.java                       # JPA Auditing 설정
├── controller/
│   └── FileRestController.java              # 파일 업로드/다운로드 REST API
├── model/
│   ├── dto/
│   │   └── FileResponseDTO.java             # 파일 응답 DTO
│   └── entity/
│       └── FileEntity.java                  # 파일 메타데이터 엔티티
├── repository/
│   └── FileRepository.java                  # 파일 Repository
└── service/
    └── FileService.java                     # 파일 비즈니스 로직
```

## 시작하기

### 사전 준비

- Java 21 이상

### 실행

```bash
./gradlew bootRun
```

서버가 기동되면 `http://localhost:8080`에서 접속 가능

업로드된 파일은 `~/file-uploads/` 디렉토리에 저장됨

## API 엔드포인트

### 파일 업로드

```
POST /api/files
```

Content-Type: `multipart/form-data`

| 파라미터 | 필수 | 설명 |
|----------|------|------|
| file | O | 업로드할 이미지 파일 (jpg, jpeg, png, gif, webp) |

Response

```json
{
  "id": 1,
  "originalName": "profile.jpg",
  "storedName": "550e8400-e29b-41d4-a716-446655440000.jpg",
  "contentType": "image/jpeg",
  "fileSize": 102400,
  "downloadUrl": "/api/files/1",
  "createdAt": "2026-01-27T10:30:00"
}
```

### 파일 목록 조회

```
GET /api/files
```

Response

```json
[
  {
    "id": 1,
    "originalName": "profile.jpg",
    "storedName": "550e8400-e29b-41d4-a716-446655440000.jpg",
    "contentType": "image/jpeg",
    "fileSize": 102400,
    "downloadUrl": "/api/files/1",
    "createdAt": "2026-01-27T10:30:00"
  }
]
```

### 파일 다운로드

```
GET /api/files/{id}
```

브라우저에서 이미지로 표시됨 (Content-Disposition: inline)

### 파일 삭제

```
DELETE /api/files/{id}
```

Response: `204 No Content`

## Swagger UI

서버 실행 후 아래 주소에서 API 문서 확인 가능

```
http://localhost:8080/swagger-ui.html
```

## 주요 구현 사항

### UUID 기반 파일명 생성

업로드된 파일은 UUID로 생성된 고유 파일명으로 저장하여 파일명 충돌과 경로 조작 공격을 방지
원본 파일명은 DB의 `originalName` 필드에 별도 보관

### 이미지 파일 전용 업로드 제한

허용 확장자(`jpg, jpeg, png, gif, webp`)와 MIME 타입(`image/jpeg, image/png, image/gif, image/webp`)을 이중으로 검사
확장자만 변경한 위조 파일 업로드를 방지

### 파일 + 메타데이터 동시 관리

파일은 로컬 파일시스템에, 메타데이터(원본명, 저장명, 경로, MIME 타입, 크기)는 H2 데이터베이스에 저장
삭제 시 물리 파일과 DB 레코드를 함께 제거

### Multipart 설정

`application.yml`에서 `max-file-size: 10MB`, `max-request-size: 10MB`로 업로드 크기를 제한
