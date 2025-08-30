# Diceritain

Diceritain은 Kotlin으로 개발된 안드로이드 애플리케이션으로, 사용자가 Dicoding Story API를 통해 스토리를 공유하고 다른 사람들의 스토리를 확인할 수 있습니다. MVVM 아키텍처를 따르며 Coroutines, DataStore, Paging 3, Room, Google Maps 등 최신 안드로이드 기술을 활용합니다. 사용자는 회원가입 및 로그인, 사진과 위치 정보를 첨부한 스토리 업로드, 오프라인을 지원하는 피드 탐색, 지도에서 스토리 위치 확인, 테마와 언어 변경, 홈 화면 위젯에서 최근 게시물 확인이 가능합니다.

## 특징

- 👤 Dicoding Story API에 회원가입 및 로그인
- 📰 오프라인 캐시가 적용된 커뮤니티 스토리 무한 스크롤 타임라인
- 🔎 위치 정보를 포함한 각 스토리의 상세 보기
- 📷 카메라 또는 갤러리 사진과 현재 위치(선택 사항)로 스토리 업로드
- 🗺️ 인터랙티브한 지도에서 스토리 위치 탐색 및 지도 유형 변경
- ⚙️ 다크 모드 전환 및 다국어 지원 (영어, 인도네시아어, 한국어, 일본어, 중국어)
- 🏠 최근 스토리를 보여주는 홈 화면 위젯

## 기술 스택

- **언어**: Kotlin
- **아키텍처**: MVVM (Model-View-ViewModel)
- **비동기 처리**: Coroutines, LiveData
- **네트워킹**: Retrofit, OkHttp, Dicoding Story API
- **영속성**: DataStore (세션 및 설정), Room (오프라인 캐시)
- **페이징**: Paging 3와 RemoteMediator
- **지도 & 위치**: Google Maps, Play Services Location, Geocoder
- **UI 컴포넌트**: RecyclerView, View Binding, Material Components, AppWidget
- **이미지 로딩**: Glide

## 스크린샷
<details><summary><b>라이트 모드 스크린샷</b></summary>
<br>
  <table>
    <tr>
      <th>로그인 페이지</th>
      <th>회원가입 페이지</th>
      <th>홈 페이지</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/6066768d-0a61-4562-8f8d-7e9c50975eab" width="300" alt="로그인 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/abfcdb56-1ba6-4236-b8f0-b44f5e56755f" width="300" alt="회원가입 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/fa006d2b-9c4c-413e-8443-410c35299bf7" width="300" alt="홈 페이지" /></td>
    </tr>
    <tr>
      <th>상세 페이지</th>
      <th>업로드 페이지</th>
      <th>설정 페이지</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/f5a3788a-3df1-44a0-92be-e6b7397019f3" width="300" alt="스토리 상세 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/41179cd1-de61-4aaa-9935-be9dacd7d9ec" width="300" alt="스토리 업로드 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/537830b1-dafa-4ad3-91ad-acd813f5051b" width="300" alt="설정 페이지" /></td>
    </tr>
    <tr>
      <th>지도 페이지</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/cff667aa-0190-4cfe-9500-df0327d26f79" width="300" alt="지도 페이지" /></td>
    </tr>
  </table>
</details>
<details><summary><b>다크 모드 스크린샷</b></summary>
<br>
  <table>
    <tr>
      <th>로그인 페이지</th>
      <th>회원가입 페이지</th>
      <th>홈 페이지</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/82ddbee9-1149-4dfe-91e4-db7a66ebff99" width="300" alt="로그인 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/9d14adf2-2431-4cbb-a1d8-0847b26e0b6c" width="300" alt="회원가입 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/95ab7bdc-81ec-4a7e-9847-21f351550209" width="300" alt="홈 페이지" /></td>
    </tr>
    <tr>
      <th>상세 페이지</th>
      <th>업로드 페이지</th>
      <th>설정 페이지</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/ce15d277-c410-4887-8f41-c23a23012090" width="300" alt="스토리 상세 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/b842ce88-4853-4c23-9fb0-d068de0d4081" width="300" alt="스토리 업로드 페이지" /></td>
      <td><img src="https://github.com/user-attachments/assets/6985686b-765d-4178-988b-34b7af57f550" width="300" alt="설정 페이지" /></td>
    </tr>
    <tr>
      <th>지도 페이지</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/c15f2a6d-13a4-4ad2-a75b-a44cf2b865d1" width="300" alt="지도 페이지" /></td>
    </tr>
  </table>
</details>

## 사전 준비

- **Android Studio** (최신 안정 버전 권장)
- **Git** (저장소 클론용)

## 시작하기

1. 저장소 클론:

   ```bash
   git clone https://github.com/khw315/Diceritain.git
   ```

2. Android Studio에서 프로젝트 열기:
   - Android Studio 실행
   - *Open an existing Android Studio project* 선택
   - 클론한 저장소 디렉터리 선택

3. 프로젝트 빌드:
   - Android Studio가 자동으로 빌드를 시도합니다.
   - 그렇지 않다면 `Build > Make Project`를 선택하세요.

4. 앱 실행:
   - Android 기기를 연결하거나 에뮬레이터 사용
   - 실행 버튼을 눌러 앱을 시작하세요.

## 앱 구조

- **로그인 & 회원가입**: 계정으로 서비스에 접근
- **스토리 목록**: 무한 스크롤과 오프라인 캐시로 다른 사용자의 스토리 탐색
- **스토리 상세**: 사진, 설명, 위치 정보를 포함한 스토리 읽기
- **스토리 추가**: 카메라/갤러리 사진에 현재 위치를 첨부하여 새 스토리 업로드
- **지도**: Google Maps에서 스토리 위치 보기 및 지도 유형 변경
- **설정**: 다크 모드, 앱 언어 변경, 로그아웃
- **홈 화면 위젯**: 최근 스토리를 위젯에서 바로 확인

## 라이선스

이 프로젝트는 **MIT 라이선스**에 따라 배포됩니다. 자세한 내용은 [LICENSE](./LICENSE) 파일을 참고하세요.

## 문의

문의 사항이나 피드백은 [email](mailto:contact@alfaisal.my.id) 또는 [LinkedIn](https://www.linkedin.com/in/fafr/)에서 연락 주세요.

영문 버전은 [README.md](./README.md), 일본어 버전은 [README.ja.md](./README.ja.md)에서 확인하세요.

