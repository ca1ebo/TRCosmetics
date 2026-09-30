# TRCosmetics 1.2.1

ItemsAdder, MagicCosmetics, HQFramework가 필요합니다.
MagicCosmetics 설정은 반드시 `permissions: false`로 적용하세요.

## 관리자 명령어

- `/치장 목록 닉네임`
- `/치장 지급 닉네임 치장ID`
- `/치장 회수 닉네임 치장ID`
- `/치장 초기화 닉네임`
- `/치장 초기화 닉네임 확인` (30초 안에 실행)

권한: `trcosmetics.admin` (기본 OP). 접속 중인 플레이어만 관리합니다.
초기화 확인은 실행 관리자와 대상에 묶이며, 보유 목록이 바뀌면 다시 확인해야 합니다.
회수 이벤트가 취소되면 실제 보유 상태에 따라 실패/남은 수를 표시합니다.
보유 데이터는 MagicCosmetics가 관리하고, 저장도 해당 플러그인의 자동 저장/퇴장 저장 설정을 따릅니다.
별도 보유 DB나 LuckPerms 연동, 콘솔 명령 실행은 추가하지 않았습니다.

## 설정

아이템 등록 메시지는 `messages`, 관리자 메시지는 `admin-messages`에서 수정합니다.
`§`와 `&` 색코드 모두 지원합니다. 등록 성공 메시지의 아이템명 자리에는 `%item%`을 사용합니다.

## 빌드

빌드: `gradlew.bat clean test jar -PoutputDirectory=build/libs`
`api-reference`에는 공식 API 소스가 포함되고 서버 JAR에는 포함되지 않습니다.

## 기존 아이템 등록 기능

ItemsAdder의 `magiccosmetics:<id>`를 MagicCosmetics의 `<id>`로 등록합니다.
등록 확인 후 아이템 1개만 차감하며 중복 보유/실패 시 소비하지 않습니다.

컴파일과 단위 테스트로 검증했으며 실제 서버에서 명령어와 HQFramework 초기화는 추가 확인이 필요합니다.

