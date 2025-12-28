# 햇살수첩 (SunlightNote) - Vue 3 Migration

React (TypeScript) 기반의 "햇살수첩 v1"을 Vue 3 (Composition API, JavaScript)로 완전히 마이그레이션한 프로젝트입니다.

## ✨ 주요 특징

- **Vue 3 Composition API** with `<script setup>` syntax
- **Vue Router 4** - 페이지 라우팅
- **Pinia** - 상태 관리
- **Vite** - 빠른 개발 서버 및 빌드
- **JavaScript** - 타입스크립트 없이 순수 JS
- **완전한 기능 구현** - 모든 React 기능을 Vue로 변환

## 🚀 시작하기

### 설치

```sh
npm install
```

### 개발 서버 실행

```sh
npm run dev
```

브라우저에서 자동으로 http://localhost:3000 이 열립니다.

### 프로덕션 빌드

```sh
npm run build
```

## 📱 주요 기능

1. **인증 시스템** - 회원가입, 로그인, 계정 비활성화/재활성화
2. **초기 설문** - 식사, 걷기, 수면, 물 섭취 습관 조사
3. **홈 화면** - 타입별 배경, 메인 캐릭터, 도감/프로필
4. **데일리 로그** - 감정, 수면, 물, 식단, 코멘트 기록
5. **주간/월간 기록** - 감정 캘린더, 차트 분석
6. **산책 기능** - 60분 꽃잎 타이머
7. **캐릭터 도감** - 4가지 타입, 수집 시스템
8. **프로필 관리** - 사용자 정보 조회/수정
9. **취미 추천** - 타입별 맞춤 콘텐츠

## 📁 프로젝트 구조

```
sunlightnote-project/
├── src/
│   ├── assets/          # CSS 스타일
│   ├── components/      # 재사용 컴포넌트
│   ├── stores/          # Pinia 상태 관리
│   ├── views/           # 페이지 컴포넌트 (14개)
│   ├── router/          # Vue Router 설정
│   ├── App.vue
│   └── main.js
├── index.html
├── vite.config.js
└── package.json
```

## 🎨 디자인 시스템

### 색상 팔레트

- **Primary**: #C18A74 (따뜻한 갈색)
- **Background**: #FFF8F0 (아이보리)
- **Card**: #F7EFE8 (연한 베이지)

### 타입별 색상

- **바람**: #DDE2E8 (연한 회색)
- **물**: #83C5E8 (파랑)
- **풀**: #7BCB6B (녹색)
- **흙**: #C18A74 (갈색)

## 🛠 기술 스택

- Vue 3.5.25
- Vue Router 4.6.3  
- Pinia 3.0.4
- Vite 7.2.4
- Node.js ≥20.19.0

## 📝 페이지 목록

1. SignUpPage - 회원가입
2. LoginPage - 로그인
3. SurveyPage - 초기 설문
4. HomePage - 홈 화면
5. DailyLogPage - 데일리 로그
6. WeeklyPage - 주간 기록
7. WeeklyAnalysisPage - 주간 분석
8. MonthlyCalendarPage - 월간 달력
9. WalkStopwatchPage - 산책 타이머
10. CharacterDexPage - 캐릭터 도감
11. CharacterDetailPage - 캐릭터 상세
12. ProfilePage - 프로필
13. ProfileEditPage - 프로필 수정
14. HobbyRecommendationPage - 취미 추천

## 🎯 주요 기능 구현

### 산책 타이머
- 꽃잎 애니메이션 (100초/개, 총 6개)
- 페이지 이동 제한 (Navigation Guard)
- Pinia store 연동

### 감정 캘린더
- 주간/월간 뷰
- 이모지 기반 감정 기록
- 날짜별 로그 확인

### 캐릭터 시스템
- 4타입 × 3-5 캐릭터
- 메인 캐릭터 설정
- 타입별 배경/추천 연동

## 🐛 참고사항

- **상태 영속성**: 현재 미구현 (새로고침 시 초기화)
- **이미지**: ImageWithFallback으로 에러 처리
- **산책 제한**: Navigation Guard로 자동 차단

## 📄 라이선스

Educational purposes only

---

**마이그레이션 완료**: 2025년 12월  
**변환**: React TypeScript → Vue 3 JavaScript
