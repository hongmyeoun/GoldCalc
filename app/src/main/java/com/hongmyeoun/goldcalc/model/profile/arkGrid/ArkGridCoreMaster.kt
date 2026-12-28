package com.hongmyeoun.goldcalc.model.profile.arkGrid

data class CoreOrderInfo(
    val type: String, // "해", "달", "별"
    val number: Int   // 1, 2, 3
)

object ArkGridCoreMaster {
    private val masterMap = mapOf(
        // 디스트로이어
        "분노의 망치" to mapOf(
            "특이점" to CoreOrderInfo("해", 1), "차원 붕괴" to CoreOrderInfo("해", 2), "어스 웨이브" to CoreOrderInfo("해", 3),
            "완벽한 제어" to CoreOrderInfo("달", 1), "중력 강화" to CoreOrderInfo("달", 2), "중력 질주" to CoreOrderInfo("달", 3),
            "끊어진 사슬" to CoreOrderInfo("별", 1), "몰아치는 해방" to CoreOrderInfo("별", 2), "무모한 한방" to CoreOrderInfo("별", 3)
        ),
        "중력 수련" to mapOf(
            "중력 역전" to CoreOrderInfo("해", 1), "중력 파괴" to CoreOrderInfo("해", 2), "그라비티 코어" to CoreOrderInfo("해", 3),
            "사건의 지평선" to CoreOrderInfo("달", 1), "중력 순환" to CoreOrderInfo("달", 2), "몰아치는 중력" to CoreOrderInfo("달", 3),
            "붕괴" to CoreOrderInfo("별", 1), "바위 칼날" to CoreOrderInfo("별", 2), "대지 부수기" to CoreOrderInfo("별", 3)
        ),
        // 발키리
        "빛의 기사" to mapOf(
            "종언" to CoreOrderInfo("해", 1), "기원" to CoreOrderInfo("해", 2), "속삭이는 검" to CoreOrderInfo("해", 3),
            "종언의 기사" to CoreOrderInfo("달", 1), "빛의 안식" to CoreOrderInfo("달", 2), "눈부신 정의" to CoreOrderInfo("달", 3),
            "진정한 종언" to CoreOrderInfo("별", 1), "성휘의 집행" to CoreOrderInfo("별", 2), "강화된 정의" to CoreOrderInfo("별", 3)
        ),
        "해방자" to mapOf(
            "빛의 은총" to CoreOrderInfo("해", 1), "성스러운 맹약" to CoreOrderInfo("해", 2), "빛이 생명을 새긴다" to CoreOrderInfo("해", 3),
            "빛의 서사" to CoreOrderInfo("달", 1), "구원의 서약" to CoreOrderInfo("달", 2), "여명이 세상을 깨우는 순간" to CoreOrderInfo("달", 3),
            "수호의 선고" to CoreOrderInfo("별", 1), "수호의 륜" to CoreOrderInfo("별", 2), "성휘의 재" to CoreOrderInfo("별", 3)
        ),
        // 버서커
        "광기" to mapOf(
            "다크 파워" to CoreOrderInfo("해", 1), "파워드라이브" to CoreOrderInfo("해", 2), "홀드 엣지" to CoreOrderInfo("해", 3),
            "어둠의 격류" to CoreOrderInfo("달", 1), "래피드 슬래쉬" to CoreOrderInfo("달", 2), "사이클론 슬래쉬" to CoreOrderInfo("달", 3),
            "광란" to CoreOrderInfo("별", 1), "연참" to CoreOrderInfo("별", 2), "지옥 뒤집기" to CoreOrderInfo("별", 3)
        ),
        "광전사의 비기" to mapOf(
            "콤비네이션" to CoreOrderInfo("해", 1), "오버 파워" to CoreOrderInfo("해", 2), "파워 코어" to CoreOrderInfo("해", 3),
            "피의 순환" to CoreOrderInfo("달", 1), "오버 버스트" to CoreOrderInfo("달", 2), "브레이크 대시" to CoreOrderInfo("달", 3),
            "분쇄 폭풍" to CoreOrderInfo("별", 1), "오버플로우" to CoreOrderInfo("별", 2), "브레이크 아웃" to CoreOrderInfo("별", 3)
        ),
        // 슬레이어
        "처단자" to mapOf(
            "단두대" to CoreOrderInfo("해", 1), "분노압축" to CoreOrderInfo("해", 2), "격노폭발" to CoreOrderInfo("해", 3),
            "단죄의 칼날" to CoreOrderInfo("달", 1), "힘의 응축" to CoreOrderInfo("달", 2), "교차된 힘" to CoreOrderInfo("달", 3),
            "처형" to CoreOrderInfo("별", 1), "분쇄" to CoreOrderInfo("별", 2), "신중한 강타" to CoreOrderInfo("별", 3)
        ),
        "포식자" to mapOf(
            "차오르는 분노" to CoreOrderInfo("해", 1), "예측불가" to CoreOrderInfo("해", 2), "회오리" to CoreOrderInfo("해", 3),
            "코어 임팩트" to CoreOrderInfo("달", 1), "분노격화" to CoreOrderInfo("달", 2), "소용돌이" to CoreOrderInfo("달", 3),
            "즉결 처형" to CoreOrderInfo("별", 1), "마무리 일격" to CoreOrderInfo("별", 2), "파괴의 바람" to CoreOrderInfo("별", 3)
        ),
        // 워로드
        "고독한 기사" to mapOf(
            "전술 제어" to CoreOrderInfo("해", 1), "창술" to CoreOrderInfo("해", 2), "종전" to CoreOrderInfo("해", 3),
            "방어 전술" to CoreOrderInfo("달", 1), "스트라이크 포인트" to CoreOrderInfo("달", 2), "랜스 차지" to CoreOrderInfo("달", 3),
            "방어 포격" to CoreOrderInfo("별", 1), "확정된 포격" to CoreOrderInfo("별", 2), "크로스 랜스" to CoreOrderInfo("별", 3)
        ),
        "전투 태세" to mapOf(
            "방패 연계" to CoreOrderInfo("해", 1), "연속 돌진" to CoreOrderInfo("해", 2), "천둥" to CoreOrderInfo("해", 3),
            "방패술" to CoreOrderInfo("달", 1), "함성 돌진" to CoreOrderInfo("달", 2), "번개폭풍" to CoreOrderInfo("달", 3),
            "방패 타격" to CoreOrderInfo("별", 1), "전차 돌진" to CoreOrderInfo("별", 2), "광역 낙뢰" to CoreOrderInfo("별", 3)
        ),
        // 홀리나이트
        "심판자" to mapOf(
            "신의 권능" to CoreOrderInfo("해", 1), "성스러운 일격" to CoreOrderInfo("해", 2), "심판 예고" to CoreOrderInfo("해", 3),
            "징벌의 시간" to CoreOrderInfo("달", 1), "천상의 검" to CoreOrderInfo("달", 2), "심판의 시간" to CoreOrderInfo("달", 3),
            "참하는 검" to CoreOrderInfo("별", 1), "신성한 검" to CoreOrderInfo("별", 2), "꿰뚫는 검" to CoreOrderInfo("별", 3)
        ),
        "축복의 오라" to mapOf(
            "천상의 대리인" to CoreOrderInfo("해", 1), "진정한 정의" to CoreOrderInfo("해", 2), "빛의 축복" to CoreOrderInfo("해", 3),
            "천상의 결의" to CoreOrderInfo("달", 1), "신성한 대의" to CoreOrderInfo("달", 2), "성전" to CoreOrderInfo("달", 3),
            "검의 기도" to CoreOrderInfo("별", 1), "폭발의 기도" to CoreOrderInfo("별", 2), "빛의 기도" to CoreOrderInfo("별", 3)
        ),
        // 기공사
        "무상신공" to mapOf(
            "무영무상" to CoreOrderInfo("해", 1), "무상기연" to CoreOrderInfo("해", 2), "축기회류" to CoreOrderInfo("해", 3),
            "진무상격" to CoreOrderInfo("달", 1), "신장대멸겁" to CoreOrderInfo("달", 2), "연태극" to CoreOrderInfo("달", 3),
            "극멸진공" to CoreOrderInfo("별", 1), "불영세" to CoreOrderInfo("별", 2), "음양결" to CoreOrderInfo("별", 3)
        ),
        "역천지체" to mapOf(
            "파천섬결" to CoreOrderInfo("해", 1), "광류연파" to CoreOrderInfo("해", 2), "백연쇄공" to CoreOrderInfo("해", 3),
            "연환섬멸" to CoreOrderInfo("달", 1), "천류섬열풍" to CoreOrderInfo("달", 2), "회기탄환" to CoreOrderInfo("달", 3),
            "광멸옥" to CoreOrderInfo("별", 1), "파공나선" to CoreOrderInfo("별", 2), "축기탄공" to CoreOrderInfo("별", 3)
        ),
        // 배틀마스터
        "오의 강화" to mapOf(
            "패황불패" to CoreOrderInfo("해", 1), "화룡순환" to CoreOrderInfo("해", 2), "오기강체" to CoreOrderInfo("해", 3),
            "패황지도" to CoreOrderInfo("달", 1), "화룡진천" to CoreOrderInfo("달", 2), "심안" to CoreOrderInfo("달", 3),
            "창풍극의" to CoreOrderInfo("별", 1), "폭룡천상" to CoreOrderInfo("별", 2), "패황권" to CoreOrderInfo("별", 3)
        ),
        "초심" to mapOf(
            "연격강타" to CoreOrderInfo("해", 1), "극의귀원" to CoreOrderInfo("해", 2), "삼문 개방" to CoreOrderInfo("해", 3),
            "초강풍각" to CoreOrderInfo("달", 1), "귀원화신" to CoreOrderInfo("달", 2), "초순환" to CoreOrderInfo("달", 3),
            "극선풍각" to CoreOrderInfo("별", 1), "파천격" to CoreOrderInfo("별", 2), "용류 강화" to CoreOrderInfo("별", 3)
        ),
        // 브레이커
        "권왕파천무" to mapOf(
            "진 권왕" to CoreOrderInfo("해", 1), "파천경" to CoreOrderInfo("해", 2), "충전된 충격" to CoreOrderInfo("해", 3),
            "권왕태세" to CoreOrderInfo("달", 1), "진 파천섬광" to CoreOrderInfo("달", 2), "충격 충전" to CoreOrderInfo("달", 3),
            "권왕십이식" to CoreOrderInfo("별", 1), "파천 돌파" to CoreOrderInfo("별", 2), "포스 건틀릿" to CoreOrderInfo("별", 3)
        ),
        "수라의 길" to mapOf(
            "파천기" to CoreOrderInfo("해", 1), "수라안" to CoreOrderInfo("해", 2), "그림자 주먹" to CoreOrderInfo("해", 3),
            "개 파천섬광" to CoreOrderInfo("달", 1), "수라결" to CoreOrderInfo("달", 2), "종횡무진" to CoreOrderInfo("달", 3),
            "전천극" to CoreOrderInfo("별", 1), "수라" to CoreOrderInfo("별", 2), "징벌" to CoreOrderInfo("별", 3)
        ),
        // 스트라이커
        "오의난무" to mapOf(
            "광파섬" to CoreOrderInfo("해", 1), "산군" to CoreOrderInfo("해", 2), "외공" to CoreOrderInfo("해", 3),
            "풍뢰보" to CoreOrderInfo("달", 1), "뇌호파천" to CoreOrderInfo("달", 2), "파한오의" to CoreOrderInfo("달", 3),
            "신왕화신" to CoreOrderInfo("별", 1), "초극뇌연격" to CoreOrderInfo("별", 2), "파극권" to CoreOrderInfo("별", 3)
        ),
        "일격필살" to mapOf(
            "호령" to CoreOrderInfo("해", 1), "광폭" to CoreOrderInfo("해", 2), "뇌호" to CoreOrderInfo("해", 3),
            "천뢰포효" to CoreOrderInfo("달", 1), "호뢰진" to CoreOrderInfo("달", 2), "벽뢰호각" to CoreOrderInfo("달", 3),
            "뇌호극권" to CoreOrderInfo("별", 1), "쌍극광폭진" to CoreOrderInfo("별", 2), "섬호뇌격" to CoreOrderInfo("별", 3)
        ),
        // 인파이터
        "극의: 체술" to mapOf(
            "대지 붕괴" to CoreOrderInfo("해", 1), "반복 도약" to CoreOrderInfo("해", 2), "투지 억제" to CoreOrderInfo("해", 3),
            "투지 강화" to CoreOrderInfo("달", 1), "치명적인 도약" to CoreOrderInfo("달", 2), "상시 강화" to CoreOrderInfo("달", 3),
            "대지 파괴" to CoreOrderInfo("별", 1), "흑룡의 도약" to CoreOrderInfo("별", 2), "연격" to CoreOrderInfo("별", 3)
        ),
        "충격 단련" to mapOf(
            "충격 폭주" to CoreOrderInfo("해", 1), "충격파" to CoreOrderInfo("해", 2), "충격 억제" to CoreOrderInfo("해", 3),
            "충격 강화" to CoreOrderInfo("달", 1), "대지 연타" to CoreOrderInfo("달", 2), "기력 절약" to CoreOrderInfo("달", 3),
            "오브 폭발" to CoreOrderInfo("별", 1), "지면 분쇄" to CoreOrderInfo("별", 2), "역발산" to CoreOrderInfo("별", 3)
        ),
        // 창술사
        "절정" to mapOf(
            "적룡의 기운" to CoreOrderInfo("해", 1), "적룡연격" to CoreOrderInfo("해", 2), "연가 창식" to CoreOrderInfo("해", 3),
            "일점 집중" to CoreOrderInfo("달", 1), "집중 강화" to CoreOrderInfo("달", 2), "청룡기" to CoreOrderInfo("달", 3),
            "진화의 끝" to CoreOrderInfo("별", 1), "한 점 돌파" to CoreOrderInfo("별", 2), "맹룡 회도" to CoreOrderInfo("별", 3)
        ),
        "절제" to mapOf(
            "질풍연격" to CoreOrderInfo("해", 1), "연가일섬" to CoreOrderInfo("해", 2), "맹룡오격" to CoreOrderInfo("해", 3),
            "맹룡의 기운" to CoreOrderInfo("달", 1), "비기승화" to CoreOrderInfo("달", 2), "연환 타격" to CoreOrderInfo("달", 3),
            "이중 비기" to CoreOrderInfo("별", 1), "환영" to CoreOrderInfo("별", 2), "연격 난무" to CoreOrderInfo("별", 3)
        ),
        // 건슬링어
        "사냥의 시간" to mapOf(
            "미드나잇 로즈" to CoreOrderInfo("해", 1), "무법지대" to CoreOrderInfo("해", 2), "유단자" to CoreOrderInfo("해", 3),
            "철갑파쇄탄" to CoreOrderInfo("달", 1), "불릿 무빙" to CoreOrderInfo("달", 2), "건법" to CoreOrderInfo("달", 3),
            "정밀 타격" to CoreOrderInfo("별", 1), "풀 매거진" to CoreOrderInfo("별", 2), "힐 스트라이크" to CoreOrderInfo("별", 3)
        ),
        "피스메이커" to mapOf(
            "티거 미스트리스" to CoreOrderInfo("해", 1), "연회의 잔향" to CoreOrderInfo("해", 2), "트루 에임" to CoreOrderInfo("해", 3),
            "제너럴리스트" to CoreOrderInfo("달", 1), "체인지 암즈" to CoreOrderInfo("달", 2), "방패 조준" to CoreOrderInfo("달", 3),
            "올라운더" to CoreOrderInfo("별", 1), "블로우 백" to CoreOrderInfo("별", 2), "핀포인트" to CoreOrderInfo("별", 3)
        ),
        // 데빌헌터
        "전술 탄환" to mapOf(
            "블러드 하운드" to CoreOrderInfo("해", 1), "데드 샷" to CoreOrderInfo("해", 2), "샷건 오버로드" to CoreOrderInfo("해", 3),
            "산탄강화" to CoreOrderInfo("달", 1), "무결점 조준" to CoreOrderInfo("달", 2), "광란의 해결사" to CoreOrderInfo("달", 3),
            "탄환 폭발" to CoreOrderInfo("별", 1), "아이언 사이트" to CoreOrderInfo("별", 2), "지배자의 탄환" to CoreOrderInfo("별", 3)
        ),
        "핸드거너" to mapOf(
            "섀도우 불릿" to CoreOrderInfo("해", 1), "히든 팽" to CoreOrderInfo("해", 2), "데드 토스" to CoreOrderInfo("해", 3),
            "하늘의 지배자" to CoreOrderInfo("달", 1), "긴박한 해결사" to CoreOrderInfo("달", 2), "이터널 리볼버" to CoreOrderInfo("달", 3),
            "불릿 샤워" to CoreOrderInfo("별", 1), "실버 불릿" to CoreOrderInfo("별", 2), "끝없는 나선" to CoreOrderInfo("별", 3)
        ),
        // 블래스터
        "포격 강화" to mapOf(
            "폭격" to CoreOrderInfo("해", 1), "슛 앤 스쿳" to CoreOrderInfo("해", 2), "포화 전차" to CoreOrderInfo("해", 3),
            "래피드 탱크" to CoreOrderInfo("달", 1), "과열된 포탄" to CoreOrderInfo("달", 2), "세이프 존" to CoreOrderInfo("달", 3),
            "시 오브 파이어" to CoreOrderInfo("별", 1), "타임 온 타겟" to CoreOrderInfo("별", 2), "초토화" to CoreOrderInfo("별", 3)
        ),
        "화력 강화" to mapOf(
            "탄약 수집가" to CoreOrderInfo("해", 1), "데몬 파이어" to CoreOrderInfo("해", 2), "점핑맨" to CoreOrderInfo("해", 3),
            "질풍 포병" to CoreOrderInfo("달", 1), "무한 연소" to CoreOrderInfo("달", 2), "도약의 순간" to CoreOrderInfo("달", 3),
            "아이언 샤워" to CoreOrderInfo("별", 1), "웰던맨" to CoreOrderInfo("별", 2), "오토 락온" to CoreOrderInfo("별", 3)
        ),
        // 스카우터
        "아르데타인의 기술" to mapOf(
            "퀀텀 오퍼레이티브" to CoreOrderInfo("해", 1), "에이전트 SMG" to CoreOrderInfo("해", 2), "펄스 노바" to CoreOrderInfo("해", 3),
            "생체 개조 기술" to CoreOrderInfo("달", 1), "불릿 템페스트" to CoreOrderInfo("달", 2), "에너지 아포칼립스" to CoreOrderInfo("달", 3),
            "배터리 출력 강화" to CoreOrderInfo("별", 1), "소각 집행" to CoreOrderInfo("별", 2), "제로백 버스트" to CoreOrderInfo("별", 3)
        ),
        "진화의 유산" to mapOf(
            "아스트라 슈트" to CoreOrderInfo("해", 1), "퀘이사 캐넌 슈트" to CoreOrderInfo("해", 2), "타이탄 슈트" to CoreOrderInfo("해", 3),
            "퍼펙트 싱크" to CoreOrderInfo("달", 1), "제로 펄스 에너지" to CoreOrderInfo("달", 2), "어썰트 타이탄" to CoreOrderInfo("달", 3),
            "초감각 동기화" to CoreOrderInfo("별", 1), "아틸러리 스탠스" to CoreOrderInfo("별", 2), "코어 리액터 증폭" to CoreOrderInfo("별", 3)
        ),
        // 트레이서
        "셀레스티얼 보우" to mapOf(
            "신궁" to CoreOrderInfo("해", 1), "스트릿 헌트리스" to CoreOrderInfo("해", 2), "무명의 사수" to CoreOrderInfo("해", 3),
            "헤비 보우스트링" to CoreOrderInfo("달", 1), "헌팅 웨폰" to CoreOrderInfo("달", 2), "절제된 움직임" to CoreOrderInfo("달", 3),
            "최후의 한 발" to CoreOrderInfo("별", 1), "긴박한 조준" to CoreOrderInfo("별", 2), "모멘텀 슈터" to CoreOrderInfo("별", 3)
        ),
        "퀘이사 프로토콜" to mapOf(
            "광자 가속" to CoreOrderInfo("해", 1), "포톤 리피터" to CoreOrderInfo("해", 2), "오로라 아처" to CoreOrderInfo("해", 3),
            "애프터버너 - 오메가" to CoreOrderInfo("달", 1), "애프터버너 - 알파" to CoreOrderInfo("달", 2), "별무리" to CoreOrderInfo("달", 3),
            "미라지 워커" to CoreOrderInfo("별", 1), "캐스케이드" to CoreOrderInfo("별", 2), "만천성하" to CoreOrderInfo("별", 3)
        ),
        // 호크아이
        "두 번째 동료" to mapOf(
            "ATB-47 퍼펙트 듀오" to CoreOrderInfo("해", 1), "TA-64 리퍼 볼트" to CoreOrderInfo("해", 2), "ATB-19 스톰리피터" to CoreOrderInfo("해", 3),
            "HSU-99 버드 스톰" to CoreOrderInfo("달", 1), "HSU-08 고강도 케이블" to CoreOrderInfo("달", 2), "HSU-37 연사 보조기" to CoreOrderInfo("달", 3),
            "HSU-06 레이저사이트" to CoreOrderInfo("별", 1), "HSU-57 근력 보조 장갑" to CoreOrderInfo("별", 2), "HSU-22 사지 안정기" to CoreOrderInfo("별", 3)
        ),
        "죽음의 습격" to mapOf(
            "TA-09 피어싱 애로우" to CoreOrderInfo("해", 1), "ATB-82 오비탈 스트라이크" to CoreOrderInfo("해", 2), "ATB-34 컨버전" to CoreOrderInfo("해", 3),
            "HSU-78 리콘" to CoreOrderInfo("달", 1), "HSU-21 실버 레인" to CoreOrderInfo("달", 2), "HSU-15 홀로그램 대거" to CoreOrderInfo("달", 3),
            "HSU-04 자동 제어 스코프" to CoreOrderInfo("별", 1), "HSU-95 정밀 조준경" to CoreOrderInfo("별", 2), "HSU-55 광학 위장 장치" to CoreOrderInfo("별", 3)
        ),
        // 바드
        "절실한 구원" to mapOf(
            "세라픽 엑센트" to CoreOrderInfo("해", 1), "브레이브 엑센트" to CoreOrderInfo("해", 2), "아리아 엑센트" to CoreOrderInfo("해", 3),
            "세라픽 펄스" to CoreOrderInfo("달", 1), "브레이브 펄스" to CoreOrderInfo("달", 2), "아리아 펄스" to CoreOrderInfo("달", 3),
            "풍요의 바람" to CoreOrderInfo("별", 1), "사운드 플러드" to CoreOrderInfo("별", 2), "벅샷 가속" to CoreOrderInfo("별", 3)
        ),
        "진실된 용맹" to mapOf(
            "불굴의 세레나데" to CoreOrderInfo("해", 1), "템페스트 리프레인" to CoreOrderInfo("해", 2), "쇼크 루프" to CoreOrderInfo("해", 3),
            "기원의 세레나데" to CoreOrderInfo("달", 1), "세컨드 임팩트" to CoreOrderInfo("달", 2), "조화의 연주" to CoreOrderInfo("달", 3),
            "음파 강화" to CoreOrderInfo("별", 1), "사운드 블리츠" to CoreOrderInfo("별", 2), "듀얼 쇼크" to CoreOrderInfo("별", 3)
        ),
        // 서머너
        "넘치는 교감" to mapOf(
            "정령 결속" to CoreOrderInfo("해", 1), "강화 폭주" to CoreOrderInfo("해", 2), "기초 훈련" to CoreOrderInfo("해", 3),
            "결속 증폭" to CoreOrderInfo("달", 1), "폭주 집중" to CoreOrderInfo("달", 2), "강풍 진화" to CoreOrderInfo("달", 3),
            "증폭 공명" to CoreOrderInfo("별", 1), "명령 각성" to CoreOrderInfo("별", 2), "전술 명령" to CoreOrderInfo("별", 3)
        ),
        "상급 소환사" to mapOf(
            "힘의 계승" to CoreOrderInfo("해", 1), "고대의 유산" to CoreOrderInfo("해", 2), "힘의 순환" to CoreOrderInfo("해", 3),
            "힘의 집중" to CoreOrderInfo("달", 1), "오쉬의 지원" to CoreOrderInfo("달", 2), "정령의 고리" to CoreOrderInfo("달", 3),
            "힘의 균형" to CoreOrderInfo("별", 1), "창세의 힘" to CoreOrderInfo("별", 2), "정령 인도자" to CoreOrderInfo("별", 3)
        ),
        // 소서리스
        "점화" to mapOf(
            "마력의 촉매" to CoreOrderInfo("해", 1), "불완전 연소" to CoreOrderInfo("해", 2), "종말의 시작" to CoreOrderInfo("해", 3),
            "점화의 문장" to CoreOrderInfo("달", 1), "연소 가속" to CoreOrderInfo("달", 2), "반복된 종말" to CoreOrderInfo("달", 3),
            "원소의 잔향" to CoreOrderInfo("별", 1), "삼중 파동" to CoreOrderInfo("별", 2), "종말의 시" to CoreOrderInfo("별", 3)
        ),
        "환류" to mapOf(
            "편향" to CoreOrderInfo("해", 1), "순환" to CoreOrderInfo("해", 2), "응축" to CoreOrderInfo("해", 3),
            "직류" to CoreOrderInfo("달", 1), "교류" to CoreOrderInfo("달", 2), "와류" to CoreOrderInfo("달", 3),
            "화뇌" to CoreOrderInfo("별", 1), "무결" to CoreOrderInfo("별", 2), "청뢰" to CoreOrderInfo("별", 3)
        ),
        // 아르카나
        "황제의 칙령" to mapOf(
            "하이 템포" to CoreOrderInfo("해", 1), "노말 인핸스" to CoreOrderInfo("해", 2), "임팩트 메이트" to CoreOrderInfo("해", 3),
            "황제의 심장" to CoreOrderInfo("달", 1), "스택 홀드" to CoreOrderInfo("달", 2), "다크 메이트" to CoreOrderInfo("달", 3),
            "다크 콜렉션" to CoreOrderInfo("별", 1), "셔플 댄스" to CoreOrderInfo("별", 2), "스피드 메이트" to CoreOrderInfo("별", 3)
        ),
        "황후의 은총" to mapOf(
            "엣지 오브 페이트" to CoreOrderInfo("해", 1), "인피니티 덱" to CoreOrderInfo("해", 2), "루인 서브셋" to CoreOrderInfo("해", 3),
            "엣지 콤보" to CoreOrderInfo("달", 1), "체인 드로우" to CoreOrderInfo("달", 2), "루인 풀셋" to CoreOrderInfo("달", 3),
            "스트림 오브 엣지" to CoreOrderInfo("별", 1), "페이탈 핸드" to CoreOrderInfo("별", 2), "루인 마이너셋" to CoreOrderInfo("별", 3)
        ),
        // 데모닉
        "멈출 수 없는 충동" to mapOf(
            "블러드 매서커" to CoreOrderInfo("해", 1), "이터널 블러드" to CoreOrderInfo("해", 2), "오미너스" to CoreOrderInfo("해", 3),
            "블러디 데몬" to CoreOrderInfo("달", 1), "고어 블리딩" to CoreOrderInfo("달", 2), "제노사이드" to CoreOrderInfo("달", 3),
            "피의 폭발" to CoreOrderInfo("별", 1), "치명적인 할퀴기" to CoreOrderInfo("별", 2), "혼돈의 악마" to CoreOrderInfo("별", 3)
        ),
        "완벽한 억제" to mapOf(
            "서프레서" to CoreOrderInfo("해", 1), "서징 스톰" to CoreOrderInfo("해", 2), "매시브 컨슘" to CoreOrderInfo("해", 3),
            "트리니티 코어" to CoreOrderInfo("달", 1), "듀얼 코어" to CoreOrderInfo("달", 2), "서브 스톰" to CoreOrderInfo("달", 3),
            "페이탈 스트라이크" to CoreOrderInfo("별", 1), "죽음의 부메랑" to CoreOrderInfo("별", 2), "파괴 광선" to CoreOrderInfo("별", 3)
        ),
        // 리퍼
        "갈증" to mapOf(
            "갈증의 악몽" to CoreOrderInfo("해", 1), "치명적인 발걸음" to CoreOrderInfo("해", 2), "피의 갈증" to CoreOrderInfo("해", 3),
            "치명적 악몽" to CoreOrderInfo("달", 1), "라스트 스피어" to CoreOrderInfo("달", 2), "출혈독" to CoreOrderInfo("달", 3),
            "급습 악몽" to CoreOrderInfo("별", 1), "치명적 연계" to CoreOrderInfo("별", 2), "다가오는 죽음" to CoreOrderInfo("별", 3)
        ),
        "달의 소리" to mapOf(
            "달의 향기" to CoreOrderInfo("해", 1), "달의 낙하" to CoreOrderInfo("해", 2), "두 개의 달" to CoreOrderInfo("해", 3),
            "페르소나" to CoreOrderInfo("달", 1), "사일런트" to CoreOrderInfo("달", 2), "더블 코어" to CoreOrderInfo("달", 3),
            "할루시네이션" to CoreOrderInfo("별", 1), "암살자의 그림자" to CoreOrderInfo("별", 2), "데스 루프" to CoreOrderInfo("별", 3)
        ),
        // 블레이드
        "버스트" to mapOf(
            "블레이드 버스트" to CoreOrderInfo("해", 1), "살상연희" to CoreOrderInfo("해", 2), "블레이드 러시" to CoreOrderInfo("해", 3),
            "버스트 코어" to CoreOrderInfo("달", 1), "쌍검난무" to CoreOrderInfo("달", 2), "데스 블리츠" to CoreOrderInfo("달", 3),
            "일격" to CoreOrderInfo("별", 1), "쾌도난마" to CoreOrderInfo("별", 2), "얼음과 불의 검" to CoreOrderInfo("별", 3)
        ),
        "잔재된 기운" to mapOf(
            "아츠 마스터" to CoreOrderInfo("해", 1), "집중의 일격" to CoreOrderInfo("해", 2), "일섬" to CoreOrderInfo("해", 3),
            "아츠 코어" to CoreOrderInfo("달", 1), "리차지" to CoreOrderInfo("달", 2), "블레이드 웨이브" to CoreOrderInfo("달", 3),
            "기본기" to CoreOrderInfo("별", 1), "잠깐의 기다림" to CoreOrderInfo("별", 2), "죽음의 검기" to CoreOrderInfo("별", 3)
        ),
        // 소울이터
        "그믐의 경계" to mapOf(
            "다크 문" to CoreOrderInfo("해", 1), "사신의 부름" to CoreOrderInfo("해", 2), "살귀의 밤" to CoreOrderInfo("해", 3),
            "크레센트" to CoreOrderInfo("달", 1), "광월야" to CoreOrderInfo("달", 2), "강탈자" to CoreOrderInfo("달", 3),
            "그믐의 지배자" to CoreOrderInfo("별", 1), "사신의 힘" to CoreOrderInfo("별", 2), "잠식된 경계" to CoreOrderInfo("별", 3)
        ),
        "만월의 집행자" to mapOf(
            "아더 디멘션" to CoreOrderInfo("해", 1), "래피드 데스" to CoreOrderInfo("해", 2), "망자의 발걸음" to CoreOrderInfo("해", 3),
            "이계의 힘" to CoreOrderInfo("달", 1), "영속자" to CoreOrderInfo("달", 2), "소울 코어" to CoreOrderInfo("달", 3),
            "이계의 지배자" to CoreOrderInfo("별", 1), "수확의 밤" to CoreOrderInfo("별", 2), "빙의" to CoreOrderInfo("별", 3)
        ),
        // 기상술사
        "이슬비" to mapOf(
            "싸라기눈" to CoreOrderInfo("해", 1), "마른 하늘에 날벼락" to CoreOrderInfo("해", 2), "해와 바람" to CoreOrderInfo("해", 3),
            "비바람이 치던 바다" to CoreOrderInfo("달", 1), "가랑비" to CoreOrderInfo("달", 2), "뜨거운 햇볕" to CoreOrderInfo("달", 3),
            "눈에 돌넣기" to CoreOrderInfo("별", 1), "우르릉 쾅쾅쾅" to CoreOrderInfo("별", 2), "나그네의 외투를 벗긴건" to CoreOrderInfo("별", 3)
        ),
        "질풍노도" to mapOf(
            "비연참" to CoreOrderInfo("해", 1), "기류 조절" to CoreOrderInfo("해", 2), "바람의 칼날" to CoreOrderInfo("해", 3),
            "우산의 춤" to CoreOrderInfo("달", 1), "상승기류" to CoreOrderInfo("달", 2), "쾌속" to CoreOrderInfo("달", 3),
            "휘몰아치기" to CoreOrderInfo("별", 1), "일점돌파" to CoreOrderInfo("별", 2), "강풍일섬" to CoreOrderInfo("별", 3)
        ),
        // 도화가
        "만개" to mapOf(
            "햇살의 품" to CoreOrderInfo("해", 1), "몽글몽글" to CoreOrderInfo("해", 2), "해님이 지켜줘요" to CoreOrderInfo("해", 3),
            "따뜻한 해" to CoreOrderInfo("달", 1), "환영문짝" to CoreOrderInfo("달", 2), "달이 내린 예언" to CoreOrderInfo("달", 3),
            "붓 콩콩" to CoreOrderInfo("별", 1), "차원의 문" to CoreOrderInfo("별", 2), "먹물 뿌리기" to CoreOrderInfo("별", 3)
        ),
        "회귀" to mapOf(
            "파죽지세" to CoreOrderInfo("해", 1), "일필휘지" to CoreOrderInfo("해", 2), "묵법화" to CoreOrderInfo("해", 3),
            "조화의 완성" to CoreOrderInfo("달", 1), "명필" to CoreOrderInfo("달", 2), "정월 대보름" to CoreOrderInfo("달", 3),
            "끝없는 파죽" to CoreOrderInfo("별", 1), "재빠른 붓" to CoreOrderInfo("별", 2), "쏟아지는 두루미" to CoreOrderInfo("별", 3)
        ),
        // 차원술사
        "공간 검사" to mapOf(
            "공간 검술" to CoreOrderInfo("해", 1), "찌르기의 대가" to CoreOrderInfo("해", 2), "차원 절단" to CoreOrderInfo("해", 3),
            "검술 강화" to CoreOrderInfo("달", 1), "포인트 어택" to CoreOrderInfo("달", 2), "정밀 조작" to CoreOrderInfo("달", 3),
            "분침 조정" to CoreOrderInfo("별", 1), "찌르기 연계" to CoreOrderInfo("별", 2), "다중 절단" to CoreOrderInfo("별", 3)
        ),
        "시간 관리자" to mapOf(
            "타임 키퍼" to CoreOrderInfo("해", 1), "왜곡된 시간선" to CoreOrderInfo("해", 2), "차원 소멸" to CoreOrderInfo("해", 3),
            "컴바인 웨폰" to CoreOrderInfo("달", 1), "타임 라인" to CoreOrderInfo("달", 2), "미닛 템포" to CoreOrderInfo("달", 3),
            "결합 강화" to CoreOrderInfo("별", 1), "비틀림" to CoreOrderInfo("별", 2), "컨버젼" to CoreOrderInfo("별", 3)
        ),
        // 환수사
        "야성" to mapOf(
            "변신술사!" to CoreOrderInfo("해", 1), "곰은 사람을 찢어" to CoreOrderInfo("해", 2), "여우가 될 운명!" to CoreOrderInfo("해", 3),
            "금술" to CoreOrderInfo("달", 1), "센 곰" to CoreOrderInfo("달", 2), "센 여우" to CoreOrderInfo("달", 3),
            "돌격 곰 여우" to CoreOrderInfo("별", 1), "필살 곰" to CoreOrderInfo("별", 2), "별빛 여우" to CoreOrderInfo("별", 3)
        ),
        "환수 각성" to mapOf(
            "무한 각성" to CoreOrderInfo("해", 1), "곰 주먹" to CoreOrderInfo("해", 2), "까마귀의 왕" to CoreOrderInfo("해", 3),
            "환수 해방" to CoreOrderInfo("달", 1), "빙글빙글" to CoreOrderInfo("달", 2), "까마귀 내려온다" to CoreOrderInfo("달", 3),
            "환영 곰" to CoreOrderInfo("별", 1), "붕붕 펀치" to CoreOrderInfo("별", 2), "까마귀 대난투" to CoreOrderInfo("별", 3)
        ),
        // 가디언나이트
        "드레드 로어" to mapOf(
            "차지 인핸스" to CoreOrderInfo("해", 1), "브랜디쉬" to CoreOrderInfo("해", 2), "에이펙스" to CoreOrderInfo("해", 3),
            "위압" to CoreOrderInfo("달", 1), "플러리쉬" to CoreOrderInfo("달", 2), "도미넌트" to CoreOrderInfo("달", 3),
            "그랜드 피날레" to CoreOrderInfo("별", 1), "일당백" to CoreOrderInfo("별", 2), "파멸" to CoreOrderInfo("별", 3)
        ),
        "업화의 계승자" to mapOf(
            "피니셔" to CoreOrderInfo("해", 1), "매니페스트" to CoreOrderInfo("해", 2), "붉은 날개" to CoreOrderInfo("해", 3),
            "노바 플레임" to CoreOrderInfo("달", 1), "리버레이션" to CoreOrderInfo("달", 2), "복수귀" to CoreOrderInfo("달", 3),
            "라스트 스탠드" to CoreOrderInfo("별", 1), "엑스큐셔너" to CoreOrderInfo("별", 2), "추격 시작" to CoreOrderInfo("별", 3)
        )
    )

    fun getCoreOrderText(engraving: String, slotName: String): String {
        val coreName = slotName.substringAfter(":").trim()
        val engravingMap = masterMap[engraving]
        if (engravingMap != null) {
            val info = engravingMap[coreName]
            if (info != null) {
                return "${info.number}" // Return just the number as requested
            }
        }
        return ""
    }
}
