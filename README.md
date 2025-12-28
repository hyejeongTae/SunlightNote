# 🌞 SunlightNote - 햇살수첩

> 혼자가 아닌 하루를 살게 하는 생활정서 통합 라이프케어서비스
> 일상의 작은 루틴을 쌓아가며 귀여운 캐릭터와 함께하는 웰빙 웹 애플리케이션

🌐 **서비스 URL**: [https://sunlightnote.site](https://sunlightnote.site)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.5.25-4FC08D.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)

---

## 📋 목차

1. [프로젝트 소개](#-프로젝트-소개)
2. [기획 배경 및 목표](#-기획-배경-및-목표)
3. [차별화 전략](#-차별화-전략)
4. [3단 솔루션 구조](#-3단-솔루션-구조)
5. [주요 기능](#-주요-기능)
6. [캐릭터 시스템](#-캐릭터-시스템)
7. [AI 추천 시스템](#-ai-추천-시스템)
8. [기술 스택](#-기술-스택)
9. [시스템 아키텍처](#-시스템-아키텍처)
10. [프로젝트 구조](#-프로젝트-구조)
11. [설치 및 실행](#-설치-및-실행)
12. [배포 가이드](#-배포-가이드)
13. [주요 화면](#-주요-화면)
14. [추진 일정](#-추진-일정)
15. [기대 효과](#-기대-효과)
16. [개발 회고](#-개발-회고)
17. [개발 팀](#-개발-팀)

---

## 🌟 프로젝트 소개

**SunlightNote (햇살수첩)** 는 사용자의 일상 데이터를 판단 없이 기록하고, 이를 기반으로 지속 가능한 사용 동기를 형성하며, 최종적으로 일상 속 미세한 행동 변화로 이어지도록 설계된 **기록 기반 웰빙 서비스**입니다.

### 서비스 철학

햇살수첩은 문제를 해결하거나 사용자를 변화시키는 서비스를 목표로 하지 않습니다.

대신, 사용자가 자신의 상태를 **객관적으로 인식**하고, 그 상태를 **지속적으로 바라볼 수 있는 환경**을 제공하며, 그 결과로 **작은 행동 변화가 자연스럽게 발생**하도록 설계된 시스템입니다.

이는 관리 중심 헬스케어가 아닌, **관찰–반응–행동 연결 중심**의 기록 서비스로 정의할 수 있습니다.

### 핵심 가치

- **객관화 (Objectification)**: 감정의 해소나 교정이 아니라 '느끼는 나'에서 '관찰 가능한 나'로 인식 전환
- **지속 가능성 (Sustainability)**: 보상과 반응을 통해 기록 행위를 일상 루틴으로 유지
- **미세한 변화 (Micro-Change)**: 누적된 데이터를 기반으로 즉시 실행 가능한 작은 행동 제안
- **동반자 경험 (Companion)**: AI와 캐릭터를 통한 감정적 지지와 공감

### 프로젝트 목표

기록이 **부담이 아닌 즐거움**이 되도록,  
귀여운 캐릭터와 함께 **작은 루틴을 쌓아가는 경험**을 제공합니다.

---

## 🎯 기획 배경 및 목표

### 문제 인식

정서적 피로와 우울감이 누적된 상태에서는  
**'관리'나 '변화 요구' 자체가 사용자에게 추가적인 부담**으로 작용할 수 있습니다.

특히 정서적으로 소진된 사용자의 경우, 다음과 같은 구조는 기록 중단의 주요 원인이 됩니다:

- ❌ **변화를 강요받는 구조**
- ❌ **목표 달성 중심의 기록 방식**

이러한 사용자에게 필요한 것은  
상태를 교정하거나 평가하는 기능이 아니라,  
**현재의 자신을 객관적으로 인식할 수 있는 구조와 환경**입니다.

#### 💡 핵심 문제 정의
> **"변화의 압박을 내려놓고, 현재를 관찰할 수 있는 상태의 부재"**

### 서비스 설계 철학

햇살수첩은 다음의 철학을 기반으로 설계되었습니다:

1. **판단 없는 기록** (Non-Judgmental Recording)
2. **즐거움 중심의 기록 경험** (Joy-Centered Experience)
3. **자연스러운 변화를 이끌어내는 기록 구조** (Natural Change)

이는 **'느끼는 나(Feeling Self)'에서 '관찰하는 나(Observing Self)'**로의 인식 전환을 목표로 합니다.

### 서비스 목표

✅ 기록을 **숙제가 아닌 즐거움**으로 전환하여, 지속 가능한 일상 루틴을 형성하는 것

✅ 기록의 결과나 성취가 아닌, **기록 행위 자체가 일상에 자연스럽게 스며들도록** 하는 것

---

## 🚀 차별화 전략

### 기존 기록 앱의 한계

기존 기록 앱은 주로 다음과 같은 구조를 따릅니다:

#### 📔 다이어리 앱
- 하루 단위 기록
- 회고·서술 중심 구조

#### 💪 신체·정신 건강 관리 앱
- 수치 및 목표 관리 중심
- 성과·달성 여부 강조

> **문제점**: 이러한 구조는 사용자의 상태가 안정적일 때는 효과적이지만,  
> 정서적 소진 상태에서는 **기록 부담과 중단 가능성을 높입니다**.

### 햇살수첩의 차별화 접근

| 구분 | 기존 서비스 | 햇살수첩 |
|-----|----------|---------|
| **피드백 방식** | 평가·점수 기반 | 캐릭터 기반 반응 및 정서적 피드백 |
| **데이터 구조** | 분절적 수치 관리 | 일상의 흐름으로 통합 분석 |
| **목표 설정** | 목표 달성 중심 | 지속성 중심 ("계속하게 만드는 구조") |
| **사용자 경험** | 성과·성취 강조 | 반응·경험 우선 |

#### 1️⃣ 피드백 방식의 전환
- ❌ 평가·점수 기반 피드백 배제
- ✅ **캐릭터 기반 반응 및 정서적 피드백** 제공

#### 2️⃣ 데이터 결합 구조
- ❌ 수면, 식사, 활동, 감정 데이터를 분절적으로 보지 않음
- ✅ **일상의 흐름으로 통합 분석**

#### 3️⃣ 지속성 중심 설계
- ❌ 목표 달성보다 **'계속하게 만드는 구조'**에 초점
- ✅ 기록 성공 여부보다 **반응 경험**을 우선 설계

---

## 🔄 3단 솔루션 구조

햇살수첩은 다음의 **3단 순환 구조**로 설계되었습니다. 이 세 단계는 단절된 기능이 아니라, **기록 → 지속 → 변화 → 다시 기록**으로 이어지는 반복적 순환 구조를 이룹니다.

```
┌─────────────────────────────────────────────────┐
│                                                 │
│   ┌──────────┐      ┌──────────┐      ┌──────────┐   │
│   │  기록    │ ───▶ │  지속    │ ───▶ │  변화    │   │
│   │ (Write)  │      │(Sustain) │      │ (Change) │   │
│   └──────────┘      └──────────┘      └──────────┘   │
│        ▲                                       │     │
│        └───────────────────────────────────────┘     │
│                    순환 구조                          │
└─────────────────────────────────────────────────┘
```

### 1️⃣ 기록 (Write)

#### 목적
사용자가 자신의 상태를 **감정적 해석 없이 데이터로 인식**하도록 지원합니다.

#### 핵심 개념
- 감정의 해소나 교정이 아니라 **객관화(Objectification)**에 초점
- '느끼는 나'에서 '관찰 가능한 나'로 인식 전환

#### 주요 기능
- **Daily Log**: 감정, 수면, 식사, 물 섭취, 활동 등 일상 데이터 기록
- **수치·선택형 입력 중심**: 직관적이고 간편한 데이터 입력
- **Auto Data**: 위치 기반 날씨, 시간 흐름에 따른 자동 데이터 축적
- **Minimal UI/UX**: 일상 흐름을 방해하지 않는 최소 개입 방식

### 2️⃣ 지속 (Sustain)

#### 목적
기록 행위를 일회성 행동이 아닌 **반복 가능한 일상 루틴**으로 유지합니다.

#### 핵심 개념
- 기록 자체를 목표로 두지 않음
- **보상과 반응**을 통해 기록 행위의 심리적 부담을 낮춤

#### 주요 기능
- **알 부화 시스템**: 
  - 초기 진입 장벽 완화를 위해 첫 기록 시 즉각적 반응 제공
  - 7일 기록 단위로 성장 구조 설계
  
- **캐릭터 수집 시스템**: 
  - 4가지 타입(Wind, Water, Earth, Sleep) 캐릭터 제공
  - 성향 기반 캐릭터 분류
  
- **직관적 보상 피드백**: 
  - 기록 결과에 대한 시각적 변화 제공
  - 성취보다 '반응'을 중심으로 한 피드백 구조
  
- **AI 동반자 인터랙션**: 
  - 캐릭터 성향에 따른 언어 톤 차별화
  - 기록을 단순 데이터가 아닌 **경험 단위**로 전환

### 3️⃣ 변화 (Change)

#### 목적
누적된 기록 데이터를 기반으로 **실행 가능한 행동 변화**를 유도합니다.

#### 핵심 개념
- 패턴 인식에 그치지 않고 **Micro-Action**으로 연결
- 일상에서 바로 실행 가능한 제안 중심

#### 주요 기능
- **패턴 인식 → 행동 연결**: 
  - 사용자의 기록 흐름 분석
  - 단순 통계가 아닌 맥락 기반 해석
  
- **맞춤형 행동 제안**: 
  - 누적 데이터 + 캐릭터 타입 기반 추천
  - 산책, 독서, 요리, 카페 방문 등 직접 실행 가능한 행동 제시
  
- **선순환 구조 설계**: 
  - 제안된 행동 → 다시 기록으로 연결
  - 기록–지속–행동의 반복 구조 완성

---

## ✨ 주요 기능

### 🔐 1. 사용자 인증 시스템
- JWT 기반 로그인/회원가입
- Spring Security를 통한 보안 관리
- 사용자 프로필 관리 및 편집

### 📝 2. 데일리 일지 (Daily Log)
하루의 건강 데이터를 **판단 없이** 종합적으로 기록합니다.

| 기록 항목 | 설명 | 3단 솔루션 역할 |
|---------|------|----------------|
| **산책시간** | 스탑워치 기능으로 산책시간 측정 | 활동량 객관화 |
| **감정** | 직관적인 이모티콘으로 감정 상태 선택 | 감정 데이터화 |
| **수면** | 수면 시작/종료 시간 기록 및 분석 | 수면 패턴 인식 |
| **물 섭취량** | ml 또는 컵 단위로 수분 섭취 기록 | 습관 추적 |
| **식단** | 아침/점심/저녁 식사 사진 및 메뉴 기록 | 식습관 시각화 |
| **하루 코멘트** | 주관적인 하루 일기 작성 | 맥락 정보 제공 |

#### 특별 기능
- **AI 하루 코멘트**: GPT API를 활용해 메인캐릭터 페르소나 기반으로 하루를 분석하고 위로, 격려, 건강 조언 제공
- **식단 이미지 업로드**: 식사 사진을 저장하여 시각적으로 식단 기록
- **즉시 수정/삭제**: 작성한 일지를 언제든지 수정하거나 삭제 가능
- **자동 데이터 수집**: 위치기반 날씨 정보 자동 기록

### 📅 3. 월간 캘린더 (Monthly Calendar)
- 달력 형식으로 한 달 전체 일지를 한눈에 조회
- 날짜별 감정 아이콘 표시로 **한 달의 감정 흐름** 파악
- AI가 추출한 핵심 키워드로 각 날짜의 하이라이트 확인
- **월간 AI 요약**: 한 달 전체를 분석한 종합 코멘트 제공
- **패턴 인식**: 반복되는 감정이나 행동 패턴 시각화

### 📊 4. 데일리 해석 리포트

#### 주간 해석 (Weekly Analysis)
- 일주일간의 걸음수, 수면, 식단, 물 섭취량 그래프
- 주간 평균 및 트렌드 분석
- 캐릭터가 제공하는 한 줄 요약 및 조언
- **좋았던 점 / 개선할 점** 피드백
- 실행 가능한 미세 행동 제안

#### 월간 요약 (Monthly Summary)
- 한 달 전체 건강 지표 종합 분석
- AI 기반 생활 패턴 탐지 및 인사이트 제공
- 다음 달을 위한 건강 목표 제안
- 맥락 기반 해석으로 의미 있는 변화 발견

### 🚶‍♂️ 5. 산책시간 측정 (Walk Stopwatch)
- 스톱워치 기능으로 산책 시간 측정
- 산책시간 데이터 일지에 자동 연동
- 산책완료 시 축하 모달 표시

### 📋 6. 설문조사 (Survey)
- 초기 사용자 건강 상태 및 루틴 조사
- 설문 결과 기반 개인화 서비스 제공

---

## 🎭 캐릭터 시스템

### 캐릭터의 역할

햇살수첩의 캐릭터는 단순한 UI 요소가 아니라, **추천 방식·언어 톤·제안 유형을 결정하는 인터페이스**로 작동합니다. 사용자의 상태에 따라 다른 방식의 **지지와 제안**을 제공합니다.

### 캐릭터 시스템 흐름
```
매주 알 지급 → 일주일 기록 → 알 부화 → 타입별 캐릭터 획득 → 도감 수집
```

### 4가지 캐릭터 타입

| 타입 | 기준 | 성향 | 역할 및 특징 |
|-----|------|------|-------------|
| 🌬️ **Wind (바람)** | 평균 걸음수 | 이성적·거리두기 | 감정에서 벗어난 객관적 조언 제공<br>활동적이고 에너제틱한 성격 |
| 💧 **Water (물)** | 수분 섭취량 | 공감·감정 중심 | 정서적 안정과 공감 제공<br>차분하고 꼼꼼한 성격 |
| 🌱 **Earth (흙)** | 식단 다양성 | 현실적·안정 | 실질적이고 지속 가능한 제안<br>따뜻하고 포근한 성격 |
| 😴 **Sleep (잠)** | 수면 패턴 | 편안함·자연스러움 | 부담 없는 일상 회복 유도<br>여유롭고 느긋한 성격 |

### 캐릭터 특징
- 각 타입마다 고유한 **말투와 성격** 보유
- **메인 캐릭터 지정** 기능으로 대표 캐릭터 설정
- 메인 캐릭터가 홈 화면과 코멘트에 등장
- **캐릭터 도감**으로 수집한 모든 캐릭터 관리
- 캐릭터별 상세 정보 및 획득 이력 확인
- 타입에 따라 **다른 추천 콘텐츠** 제공

### 부화 로직
- **초기 진입 장벽 완화**: 첫 기록 시 즉각적 알 부화 반응
- **7일 기록 주기**: 일주일 단위로 새로운 알 or 캐릭터 획득 기회
- **데이터 기반 타입 결정**: 직전 7일간의 기록 패턴 분석하여 가장 두드러진 특성으로 캐릭터 타입 결정

---

## 🤖 AI 추천 시스템

### AI의 역할 정의

햇살수첩의 AI는 **판단자나 교정자가 아닙니다**. 선택지를 정리하고 행동 가능성을 높이는 **보조 도구**로서, 제안 결과는 강제되지 않습니다.

### 추천 영역 및 기술 구성

| 추천 유형 | 캐릭터 타입 | 설명 | 활용 기술 |
|---------|-----------|------|----------|
| 📚 **도서 추천** | Wind (바람) | 사용자의 감정 상태와 관심사 기반 도서 추천<br>기분 전환 및 공부를 위한 도서 큐레이션 | Kakao Book Search API + GPT-4.1 |
| 🍳 **레시피 영상 추천** | Earth (흙) | 영양균형을 기록 개선 고려한 레시피 영상<br>제철 재료, 간편 요리 등 맞춤 추천<br>채널 코멘트 영상 포함 | YouTube API + GPT-4.1 |
| ☕ **카페 추천** | Water (물) | 위치 기반 사용자의 현재 상태에 맞는<br>분위기/메뉴가 있는 카페 탐색<br>블로그 리뷰 기반 상세 정보 제공 | Kakao Map API<br>Naver Blog Search API<br>GPT-4.1 |
| 🥾 **산책로 추천** | Sleep (잠) | 사용자 위치 기반 거리와 경로<br>산책 강도 및 향상 코스 제공<br>편안한 일상 회복을 위한 산책로 | Kakao Map API + GPT-4.1 |

### AI 기능 상세

#### 1. 일일 코멘트 생성
- **입력**: 하루의 걸음수, 감정, 수면, 식단, 사용자 코멘트
- **출력**: 따뜻하고 격려적인 AI 코멘트
- **특징**: 메인 캐릭터의 성격과 말투를 반영

#### 2. 월간 키워드 추출
- **입력**: 한 달간의 일일 코멘트
- **출력**: 각 날짜별 핵심 키워드 1-2개
- **용도**: 월간 캘린더에서 한눈에 한 달 파악

#### 3. 월간 요약 생성
- **입력**: 한 달간의 건강 데이터 통계
- **출력**: 종합 분석 및 다음 달 목표 제안
- **특징**: 감정 흐름, 수면 패턴, 식습관 등 다각도 분석

#### 4. 주간 분석 리포트
- **입력**: 일주일 건강 데이터
- **출력**: 좋았던 점/개선할 점 + 캐릭터 한 줄 요약
- **특징**: 타입별 캐릭터 말투로 친근하게 전달

#### 5. 개인화 일일 추천
- **입력**: 사용자의 메인 캐릭터 타입 + 최근 기록 데이터
- **출력**: 타입별 맞춤 추천 (산책로/카페/도서/레시피)
- **특징**: 위치 기반 또는 계절/상황 고려, 즉시 실행 가능한 제안

### AI 프롬프트 설계 원칙

1. **공감과 격려**: 부정적이지 않고 긍정적인 피드백
2. **구체성**: 단순 칭찬이 아닌 데이터 기반 분석
3. **개인화**: 캐릭터 성격을 반영한 말투
4. **실행 가능성**: 다음 행동을 제안 (Micro-Action)
5. **비판단적 태도**: 문제 지적이 아닌 관찰과 제안

---

## 🛠 기술 스택

### Frontend
| 기술 | 버전 | 용도 |
|-----|------|------|
| **Vue.js** | 3.5.25 | 프론트엔드 프레임워크 |
| **Vue Router** | 4.6.3 | SPA 라우팅 |
| **Pinia** | 3.0.4 | 상태 관리 |
| **Pinia Plugin Persistedstate** | 4.7.1 | 상태 영속성 관리 |
| **Axios** | 1.13.2 | HTTP 클라이언트 |
| **Vite** | 7.2.4 | 빌드 도구 |

### Backend
| 기술 | 버전 | 용도 |
|-----|------|------|
| **Java** | 17 | 프로그래밍 언어 |
| **Spring Boot** | 3.2.4 | 백엔드 프레임워크 |
| **Spring Security** | - | 인증/인가 보안 |
| **MyBatis** | 3.0.5 | ORM |
| **MySQL** | 8.0+ | 데이터베이스 |
| **JWT** | 0.12.6 | 토큰 기반 인증 |
| **Lombok** | - | 코드 간소화 |

### AI & External APIs
| 서비스 | 용도 |
|--------|------|
| **OpenAI GPT API** | 일지 코멘트, 키워드 추출, 추천 생성 |
| **Kakao Book Search API** | 도서 추천 (Wind 타입) |
| **Kakao Map API** | 산책로·카페 위치 기반 추천 |
| **YouTube API** | 레시피 영상 추천 (Earth 타입) |
| **Naver Blog API** | 카페 리뷰 정보 제공 |

### Development Tools
- **Maven**: 의존성 관리 및 빌드
- **Springdoc OpenAPI**: API 문서화
- **Git**: 버전 관리

---

## 🏗 시스템 아키텍처

```
┌─────────────────┐
│   Vue.js SPA    │  Frontend (Port: 5173)
│  (SunlightNote  │
│     Front)      │
└────────┬────────┘
         │ HTTP/REST API
         │ (JWT Authentication)
         ↓
┌─────────────────┐
│  Spring Boot    │  Backend (Port: 8080)
│    REST API     │
│                 │
│  ┌───────────┐  │
│  │ Security  │  │  JWT 인증/인가
│  └───────────┘  │
│  ┌───────────┐  │
│  │Controller │  │  요청 처리
│  └───────────┘  │
│  ┌───────────┐  │
│  │  Service  │  │  비즈니스 로직
│  └───────────┘  │  - 3단 솔루션 구현
│  ┌───────────┐  │  - AI 통합
│  │  MyBatis  │  │  데이터 접근
│  └───────────┘  │
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│     MySQL       │  Database
│   (건강 데이터)  │
└─────────────────┘

External APIs:
┌─────────────────┐
│  OpenAI GPT     │  AI 코멘트 생성
└─────────────────┘
┌─────────────────┐
│  Kakao APIs     │  Map, Book 검색
└─────────────────┘
┌─────────────────┐
│  Naver APIs     │  카페 정보 검색
└─────────────────┘
┌─────────────────┐
│  YouTube API    │  레시피 영상
└─────────────────┘
```

### 데이터 흐름
1. **사용자 요청**: Vue.js → Axios → Spring Boot REST API
2. **인증**: JWT 토큰 검증 (Spring Security)
3. **비즈니스 로직**: Service Layer에서 3단 솔루션 처리
4. **AI 통합**: 필요시 OpenAI 및 외부 API 호출
5. **데이터 저장/조회**: MyBatis → MySQL
6. **응답 반환**: JSON 형식으로 Frontend에 전달

---

## 📁 프로젝트 구조

```
java_seoul_16_ryusujeong_taehyejeong/
│
├── 📂 SunlightNote/                    # 백엔드 (Spring Boot)
│   ├── src/main/java/com/sunlightnote/
│   │   ├── SunlightNoteApplication.java
│   │   ├── config/                     # 설정 파일 (Security, CORS 등)
│   │   ├── domain/                     # 도메인별 패키지
│   │   │   ├── user/                   # 사용자 관련
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   └── dto/
│   │   │   ├── dailylog/               # 일일 일지 (Write)
│   │   │   ├── character/              # 캐릭터 시스템 (Sustain)
│   │   │   ├── analysis/               # 건강 분석
│   │   │   ├── recommendation/         # 추천 기능 (Change)
│   │   │   └── ...
│   │   ├── external/                   # 외부 API 연동 (OpenAI, Kakao 등)
│   │   └── global/                     # 공통 기능 (Exception, Utils)
│   ├── src/main/resources/
│   │   ├── application.properties      # 설정 파일
│   │   ├── mapper/                     # MyBatis XML Mapper
│   │   └── static/                     # 정적 파일 (이미지 업로드 등)
│   └── pom.xml                         # Maven 의존성 관리
│
├── 📂 SunlightNoteFront/               # 프론트엔드 (Vue.js)
│   └── sunlightnote-project/
│       ├── src/
│       │   ├── main.js                 # 앱 진입점
│       │   ├── App.vue                 # 루트 컴포넌트
│       │   ├── views/                  # 페이지 컴포넌트
│       │   │   ├── HomePage.vue        # 홈 화면
│       │   │   ├── LoginPage.vue       # 로그인
│       │   │   ├── SignUpPage.vue      # 회원가입
│       │   │   ├── DailyLogPage.vue    # 일지 작성 (Write)
│       │   │   ├── DailyLogViewPage.vue # 일지 조회
│       │   │   ├── MonthlyCalendarPage.vue # 월간 캘린더
│       │   │   ├── CharacterDexPage.vue # 캐릭터 도감 (Sustain)
│       │   │   ├── CharacterDetailPage.vue # 캐릭터 상세
│       │   │   ├── WeeklyAnalysisPage.vue # 주간 분석 (Change)
│       │   │   ├── EggHatchPage.vue    # 알 부화 (Sustain)
│       │   │   ├── WalkStopwatchPage.vue # 걸음수 측정
│       │   │   ├── DailyRecommendationViewPage.vue # 일일 추천 (Change)
│       │   │   └── recommend/          # 타입별 추천 페이지
│       │   │       ├── BookRecommendView.vue    # 도서 (Wind)
│       │   │       ├── RecipeRecommendView.vue  # 레시피 (Earth)
│       │   │       ├── CafeRecommendView.vue    # 카페 (Water)
│       │   │       └── TrailRecommendView.vue   # 산책로 (Sleep)
│       │   ├── components/             # 재사용 컴포넌트
│       │   │   ├── BottomNav.vue       # 하단 네비게이션
│       │   │   ├── CharacterCard.vue   # 캐릭터 카드
│       │   │   └── ...
│       │   ├── stores/                 # Pinia 스토어
│       │   │   ├── app.js              # 전역 상태
│       │   │   └── auth.js             # 인증 상태
│       │   ├── api/                    # API 호출 함수
│       │   ├── router/                 # 라우팅 설정
│       │   ├── assets/                 # 이미지, 아이콘 등
│       │   └── utils/                  # 유틸리티 함수
│       ├── package.json                # npm 의존성
│       └── vite.config.js              # Vite 설정
│
├── 📂 sql/                             # 데이터베이스 스키마
├── 📂 resources/                       # 프로젝트 리소스 (이미지 등)
├── 📂 screenshot/                      # UI 스크린샷
├── 📄 README.md                        # 프로젝트 문서
└── 📄 WBS.md                           # 작업 분해 구조
```

---

## 🚀 설치 및 실행

### 사전 요구사항
- **Java**: JDK 17 이상
- **Node.js**: v20.19.0 또는 v22.12.0 이상
- **MySQL**: 8.0 이상
- **Maven**: 3.6 이상 (또는 내장된 Maven Wrapper 사용)

### 1️⃣ 데이터베이스 설정

```bash
# MySQL 접속
mysql -u root -p

# 데이터베이스 생성
CREATE DATABASE sunlightnote-database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 사용자 생성 및 권한 부여 (선택사항)
CREATE USER 'sunlightnote'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON sunlightnote-database.* TO 'sunlightnote'@'localhost';
FLUSH PRIVILEGES;

# 스키마 적용
USE sunlightnote-database;
SOURCE sql/schema.sql;
SOURCE sql/data.sql;
```

### 2️⃣ 백엔드 설정 및 실행

```bash
# 백엔드 디렉토리로 이동
cd SunlightNote

# application.properties 설정
# src/main/resources/application.properties 파일 수정
# - 데이터베이스 연결 정보
# - OpenAI API 키
# - Kakao API 키
# - YouTube API 키
# - JWT Secret Key 등

# 빌드 및 실행 (Maven)
mvn clean install
mvn spring-boot:run

# 또는 Maven Wrapper 사용
./mvnw clean install
./mvnw spring-boot:run
```

백엔드 서버는 `http://localhost:8080`에서 실행됩니다.

#### application.properties 예시
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/sunlightnote?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul
spring.datasource.username=your_username
spring.datasource.password=your_password

# MyBatis
mybatis.mapper-locations=classpath:mapper/**/*.xml
mybatis.type-aliases-package=com.sunlightnote.domain

# JWT
jwt.secret=your_jwt_secret_key_here
jwt.expiration=86400000

# OpenAI API
openai.api.key=your_openai_api_key_here

# Kakao API
kakao.api.key=your_kakao_rest_api_key_here

# YouTube API
youtube.api.key=your_youtube_api_key_here

# File Upload
file.upload.dir=uploads/
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

### 3️⃣ 프론트엔드 설정 및 실행

```bash
# 프론트엔드 디렉토리로 이동
cd SunlightNoteFront/sunlightnote-project

# 의존성 설치
npm install

# 개발 서버 실행
npm run dev

# 프로덕션 빌드 (배포용)
npm run build
```

프론트엔드 개발 서버는 `http://localhost:3000`에서 실행됩니다.

### 4️⃣ API 문서 확인

백엔드 서버 실행 후, Swagger UI를 통해 API 문서를 확인할 수 있습니다:
```
http://localhost:8080/swagger-ui/index.html
```

---

## 🖼 주요 화면

### 1️⃣ 데일리 로그 작성 및 조회 + 알 부화

![데일리 로그 작성 및 알 부화](screenshot/데일리로그작성및조회+알부화.gif)

- **기록 (Write)**: 걸음수, 감정, 수면, 식단 등 종합 기록
- **AI 코멘트**: 하루를 분석한 따뜻한 피드백 자동 생성
- **알 부화**: 첫 기록 시 즉각적인 캐릭터 획득 경험
- 최소 개입 UI/UX로 빠르고 간편한 기록

### 2️⃣ 캐릭터 도감 및 상세 조회 + 메인 캐릭터 설정

![캐릭터 도감](screenshot/캐릭터도감및조회+메인캐릭터설정.gif)

- **지속 (Sustain)**: 수집한 모든 캐릭터 관리
- **메인 캐릭터 지정**: 대표 캐릭터 설정으로 개인화
- **캐릭터 상세 정보**: 타입별 특성 및 성향 확인
- 도감 수집을 통한 지속적인 동기부여

### 3️⃣ 데일리 추천 조회

![데일리 추천](screenshot/데일리추천조회.gif)

- **변화 (Change)**: 캐릭터 타입별 맞춤 추천
- **실행 가능한 제안**: 산책로, 카페, 도서, 레시피 등
- **즉시 실행 가능**: 위치 기반 또는 상황 고려
- AI 기반 개인화 추천으로 작은 행동 변화 유도

### 4️⃣ 캐릭터별 AI 코멘트 스타일

각 캐릭터 타입마다 고유한 말투와 성격으로 코멘트를 제공합니다.

#### 🌬️ Wind (바람) - 이성적·객관적
![Wind 코멘트](screenshot/windcomments.gif)

#### 💧 Water (물) - 공감·감정 중심
![Water 코멘트](screenshot/watercomments.gif)

#### 🌱 Earth (흙) - 현실적·안정
![Earth 코멘트](screenshot/earthcomments.gif)

#### 🍃 Grass (잠) - 편안함·자연스러움
![Grass 코멘트](screenshot/grasscomments.gif)

---

##  배포 가이드

햇살수첩은 **AWS EC2**와 **RDS**를 활용하여 배포되며, **Docker**를 사용하여 일관된 배포 환경을 구성합니다.

### 배포 아키텍처

```
┌─────────────────────────────────────────────────────┐
│                   AWS Cloud                         │
│                                                     │
│  ┌──────────────────────────────────────────────┐  │
│  │           EC2 Instance                       │  │
│  │                                              │  │
│  │  ┌────────────────────────────────────────┐ │  │
│  │  │         Docker Container            │ │  │
│  │  │                                      │ │  │
│  │  │  ┌──────────────────────────────┐   │ │  │
│  │  │  │  Spring Boot Application    │   │ │  │
│  │  │  │  (Port: 8080)               │   │ │  │
│  │  │  │                              │   │ │  │
│  │  │  │  - REST API                  │   │ │  │
│  │  │  │  - JWT Authentication        │   │ │  │
│  │  │  │  - AI Integration            │   │ │  │
│  │  │  └──────────────────────────────┘   │ │  │
│  │  │                                      │ │  │
│  │  │  ┌──────────────────────────────┐   │ │  │
│  │  │  │  Vue.js Static Files        │   │ │  │
│  │  │  │  (dist/)                    │   │ │  │
│  │  │  │                              │   │ │  │
│  │  │  │  - Served by Spring Boot     │   │ │  │
│  │  │  │  - SPA Routing               │   │ │  │
│  │  │  └──────────────────────────────┘   │ │  │
│  │  │                                      │ │  │
│  │  └────────────────────────────────────┘ │  │
│  │                                              │  │
│  └──────────────────────────────────────────────┘  │
│                        │                            │
│                        │ JDBC Connection            │
│                        ↓                            │
│  ┌──────────────────────────────────────────────┐  │
│  │            Amazon RDS (MySQL)                │  │
│  │                                              │  │
│  │  - sunlightnote Database                    │  │
│  │  - Multi-AZ Deployment                      │  │
│  │  - Automated Backups                        │  │
│  └──────────────────────────────────────────────┘  │
│                                                     │
└─────────────────────────────────────────────────────┘
                        ↕
              HTTPS (Port: 443)
           sunlightnote.site
                        ↕
              ┌──────────────────┐
              │      Users       │
              │ (Web Browsers)   │
              └──────────────────┘
```

### 배포 구성 특징

#### 🌐 도메인 및 HTTPS
- **도메인**: `sunlightnote.site`
- **SSL/TLS**: Let's Encrypt를 통한 무료 SSL 인증서
- **자동 갱신**: Certbot을 통한 인증서 자동 갱신 설정
- **보안**: HTTP → HTTPS 자동 리다이렉션

#### 📦 단일 EC2 인스턴스 배포
- **백엔드**: Spring Boot JAR 파일을 Docker 컨테이너로 실행
- **프론트엔드**: Vue.js 빌드 결과물(dist/)을 Spring Boot의 정적 리소스로 포함
- **장점**: 
  - 간소화된 배포 구조
  - CORS 이슈 최소화
  - 리소스 효율성

#### 🗄️ Amazon RDS for MySQL
- 관리형 데이터베이스 서비스
- 자동 백업 및 복구
- Multi-AZ 배포 옵션

#### 🐳 Docker 컨테이너화
- 일관된 개발/배포 환경
- 환경 변수 기반 설정 관리
- 간편한 스케일링 및 롤백

---

### 1️⃣ 프론트엔드 빌드

배포 전에 Vue.js 애플리케이션을 정적 파일로 빌드합니다.

```bash
# 프론트엔드 디렉토리로 이동
cd SunlightNoteFront/sunlightnote-project

# 프로덕션 빌드
npm run build

# dist/ 디렉토리 생성 확인
ls dist/
```

빌드된 `dist/` 폴더를 Spring Boot의 `src/main/resources/static/` 디렉토리로 복사합니다.

```bash
# Windows
xcopy /E /I dist ..\\..\\SunlightNote\\src\\main\\resources\\static

# Linux/Mac
cp -r dist/ ../../SunlightNote/src/main/resources/static/
```

---

### 2️⃣ Docker 설정

#### Dockerfile

프로젝트 루트에 `Dockerfile`을 생성합니다:

```dockerfile
# Multi-stage build for optimized image size

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and download dependencies
COPY SunlightNote/pom.xml .
RUN mvn dependency:go-offline

# Copy source code and build
COPY SunlightNote/src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Create uploads directory for file storage
RUN mkdir -p /app/uploads

# Expose port
EXPOSE 8080

# Set environment variables (can be overridden)
ENV SPRING_PROFILES_ACTIVE=prod

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### .dockerignore

```
.git
.idea
.vscode
node_modules
SunlightNoteFront/node_modules
SunlightNote/target
*.log
*.md
```

---

### 3️⃣ AWS RDS 설정

#### RDS 인스턴스 생성

1. **AWS Console** → **RDS** → **Create Database**
2. 설정:
   - **Engine**: MySQL 8.0
   - **DB Instance Identifier**: `sunlightnote-db`
   - **Master Username**: `admin`
3. **Security Group**: EC2에서 접근 가능하도록 Inbound Rule 추가 (Port 3306)

#### 데이터베이스 초기화

```bash
mysql -h sunlightnote-db.xxxxxx.region.rds.amazonaws.com -u admin -p

CREATE DATABASE sunlightnote CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sunlightnote;
source sql/schema.sql;
```

---

### 4️⃣ AWS EC2 설정 및 배포

#### EC2 인스턴스 생성

- **AMI**: Amazon Linux 2023 또는 Ubuntu 22.04
- **Instance Type**: `t2.micro` (Free tier) 또는 필요에 따라
- **Security Group**: HTTP (80), HTTPS (443), SSH (22) 오픈


### ✅ 배포 체크리스트

- [o] Vue.js 프로덕션 빌드 완료
- [o] 정적 파일을 Spring Boot `static/` 디렉토리에 복사
- [o] RDS 데이터베이스 생성 및 스키마 적용
- [o] RDS Security Group 설정
- [o] EC2 Security Group 설정
- [o] 환경 변수 파일 생성
- [o] Docker 이미지 빌드 및 배포
- [o] 애플리케이션 정상 작동 확인
- [o] 도메인 설정 (`sunlightnote.site`)
- [o] SSL 인증서 설정 (Let's Encrypt)
- [o] HTTPS 리다이렉션 적용
- [o] 프로덕션 환경 최종 테스트

---

## �📅 추진 일정

### 단계별 추진 계획

#### 00. 기획 및 설계
- ✅ 서비스 콘셉트 정립
- ✅ 와이어프레임 작성
- ✅ 시스템 아키텍처 설계
- ✅ DB 스키마 구성

#### 01. 백엔드 개발
- ✅ Spring Boot 기반 API 구현
- ✅ MySQL 연동
- ✅ 외부 API 통합

#### 02. AI 연동
- ✅ 프롬프트 설계
- ✅ 캐릭터 성향별 응답 구조 구현
- ✅ 추천 알고리즘 적용

#### 03. 프론트엔드 개발
- ✅ Vue.js 기반 화면 구현
- ✅ Pinia 상태 관리
- ✅ Axios 연동

#### 04. 테스트 및 배포
- ✅ 통합 테스트
- ✅ AWS 서버 및 RDS 구축
- ✅ 최종 배포

---

## 🎁 기대 효과

### 개인적 효과 (Personal)
- **'느끼는 나'에서 '관찰하는 나'로의 인식 전환**
- 감정 과부하 완화
- 데이터 시각화를 통한 생활 리듬 인식

### 정서적 효과 (Emotional)
- **캐릭터와의 유대 형성**을 통한 고립감 완화
- 지속적인 긍정 피드백 제공
- 기록 중단 없이 감정 상태 유지 가능

### 행동적 효과 (Behavioral)
- AI 추천을 통한 **구체적 행동 제안**
- 사회적 접점으로의 자연스러운 확장
- 일상 속 **작은 변화의 실현 가능성** 증가

---

## 📝 개발 회고

### ✅ Keep (계속할 것)

초기 단계에서 **상세한 기능 구상과 클래스 다이어그램을 설계**하여  
이후 개발 과정에서의 **Git 충돌을 최소화**함

- 체계적인 설계 문서 작성
- 도메인별 명확한 역할 분리
- 정기적인 코드 리뷰 및 동기화

### ⚠️ Problem (문제점)

프로젝트 개발 환경 및 배포 환경 간 **설정 차이**로 인해  
배포 과정에서 예상치 못한 오류가 반복적으로 발생

- 로컬과 서버 환경 간 DB 설정 차이
- API 키 관리 방식 불일치
- CORS 및 보안 설정 이슈

### 🔄 Try (개선할 것)

서비스 개발 초기 단계에서  
**서버 배포 환경을 선제적으로 구축**

환경 차이로 인한 시행착오를 사전에 감소시키는 방향으로 개선 예정

- **Docker**를 활용한 환경 통일
- **CI/CD 파이프라인** 구축
- **환경 변수 관리** 체계화

---

## 💡 결론

햇살수첩은 **사용자를 변화시키거나 교정하는 서비스가 아닙니다**.

이 서비스는 사용자가 자신의 상태를 **있는 그대로 인식**할 수 있는 구조를 제공하고,  
그 인식이 쌓인 결과로 **작은 행동 변화가 자연스럽게 발생**하도록 설계된 시스템입니다.

**기록 → 지속 → 행동**으로 이어지는 이 구조는  
관리 중심 서비스와 구분되는 햇살수첩만의 핵심 가치입니다.

---

## 📊 데이터베이스 설계

### 주요 테이블
- `users`: 사용자 정보
- `daily_logs`: 일일 건강 기록 (Write)
- `daily_meals`: 식사 기록
- `characters`: 캐릭터 정보
- `user_characters`: 사용자별 보유 캐릭터 (Sustain)
- `eggs`: 알 지급 이력 (Sustain)
- `monthly_summaries`: 월간 요약
- `weekly_analyses`: 주간 분석 (Change)
- `recommendations`: 일일 추천 (Change)
- `surveys`: 설문조사 응답

자세한 스키마는 `sql/` 디렉토리를 참조하세요.

---

## 🔒 보안

- **JWT 토큰 인증**: Stateless 인증 방식
- **Spring Security**: 엔드포인트 보호
- **비밀번호 암호화**: BCrypt 해싱
- **CORS 설정**: 허용된 Origin만 API 접근 가능
- **SQL Injection 방지**: MyBatis PreparedStatement 사용
- **API 키 보호**: 환경 변수 또는 properties 파일로 관리

---

## 🧪 테스트

```bash
# 백엔드 테스트
cd SunlightNote
mvn test

# 프론트엔드 테스트 (설정 시)
cd SunlightNoteFront/sunlightnote-project
npm run test
```

---

## 📈 향후 개발 계획

### Phase 1 (완료)
- ✅ 로그인/회원가입
- ✅ 데일리 일지 작성 (Write)
- ✅ AI 하루 코멘트
- ✅ 캐릭터 시스템 (Sustain)
- ✅ 월간 캘린더
- ✅ 타입별 추천 시스템 (Change)

### Phase 2 (진행 중)
- 🔄 주간/월간 분석 고도화
- 🔄 추천 시스템 개선 (더 정교한 맥락 분석)
- 🔄 알림 기능 추가
- 🔄 3단 솔루션 순환 구조 강화

### Phase 3 (예정)
- 📱 모바일 앱 (React Native)
- 🌐 소셜 기능 (친구와 함께 챌린지)
- 📊 더 다양한 건강 지표 추가
- 🎯 목표 설정 및 달성 시스템
- 🏆 업적 및 보상 시스템
- 🔍 패턴 인식 고도화

---

##  개발 팀

**서울 16반 팀 프로젝트**

- **류수정** (Ryusujeong)
- **태혜정** (Taehyejeong)

**개발 기간**: 2025년 11월 ~ 2025년 12월

---

## 📝 라이선스

이 프로젝트는 학습 목적으로 제작되었습니다.

---

## 🙏 감사의 말

- **OpenAI**: GPT API 제공
- **Kakao Developers**: Map, Book Search API
- **YouTube**: Data API
- **멀티캠퍼스**: 교육 및 지원
- **Spring Community**: 풍부한 문서와 라이브러리
- **Vue.js Community**: 강력한 프론트엔드 프레임워크

---

## 📞 문의

프로젝트에 대한 문의사항이나 버그 제보는 GitHub Issues를 이용해주세요.

---

**Made with ❤️ by Team SunlightNote**

> "매일 조금씩, 건강하게 성장하는 하루"  
> "기록–지속–변화의 선순환"  
> "느끼는 나에서 관찰하는 나로"
