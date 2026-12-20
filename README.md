# Java Swing 프로젝트

Java Swing으로 구현한 데스크톱 프로그램 네 가지입니다. 각 폴더는 독립된 Eclipse 프로젝트이며 JDK 17 이상으로 실행할 수 있습니다.

| 프로젝트 | 주요 기능 | 시작 클래스 |
| --- | --- | --- |
| [4×4 컬러 바둑판](color-board) | 2인용 4목 게임, 승리 판정, 무르기, 공격과 방어를 고려한 추천 수 | [Plate4x4Frame](color-board/Plate4x4Frame.java) |
| [블록 배치 편집기](block-studio) | 블록 생성과 드래그, 격자 맞춤, 실행 취소와 다시 실행, 배치 저장과 복원 | [BlockCreationAndDraggingFrame](block-studio/src/BlockCreationAndDraggingFrame.java) |
| [방향키 바둑판과 미로](swing-maze) | 방향키 이동, 무작위 미로 생성, 너비 우선 탐색으로 최단 경로 표시 | [BlockMovingByKeyFrame](swing-maze/src/BlockMovingByKeyFrame.java) |
| [동전 교환기](money-changer) | 선택한 화폐로 큰 단위부터 교환하고 화폐별 개수와 잔액 계산 | [MoneyChangerFrame](money-changer/src/MoneyChangerFrame.java) |

## Eclipse에서 실행하기

1. 저장소를 복제하고 Eclipse에서 **File → Import → General → Existing Projects into Workspace**를 선택합니다.
2. 저장소의 루트 폴더를 지정하고 네 프로젝트를 가져옵니다.
3. 위 표의 시작 클래스를 열고 **Run As → Java Application**을 선택합니다.

## 사용 예시

- **4목 게임**에서 빈 칸을 클릭해 흑돌과 백돌을 번갈아 놓습니다. Ctrl+H로 추천 수를 보고 Ctrl+Z로 마지막 수를 취소할 수 있습니다.
- **블록 배치 편집기**에서 M키로 블록을 만든 뒤 마우스로 옮깁니다. 불러오기 버튼으로 [예시 배치](block-studio/배치예시.blocks)를 열 수 있습니다.
- **미로 도전 모드**에서 방향키로 회색 벽을 피해 도착점으로 이동합니다. H키로 현재 위치에서 출발하는 최단 경로를 확인합니다.
- **동전 교환기**에 65381을 입력하고 계산을 누릅니다. 1원 동전 사용을 해제하면 65,380원이 교환되고 1원이 남습니다.
