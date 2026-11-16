package com.example.JavaProject.domain.games.dto;

import com.example.JavaProject.domain.characters.entity.CharacterStatus;
import com.example.JavaProject.domain.characters.entity.Position;
import com.example.JavaProject.domain.characters.entity.StatType;
import com.example.JavaProject.domain.endings.entity.EndReason;
import com.example.JavaProject.domain.endings.entity.EndingType;
import com.example.JavaProject.global.enums.DecreeType;
import com.example.JavaProject.global.enums.Grade;

import java.util.List;
import java.util.Map;

/**
 * 게임 화면에 필요한 정보를 한 번에 돌려준다.
 * 어떤 사건·대상에 카드를 쓸 수 있는지도 서버가 계산해 내려주므로, 화면은 규칙을 다시 구현하지 않는다.
 *
 * @param executors 수행을 맡길 수 있는 인물 ID
 * @param log 최근 이벤트 로그 (최신순)
 * @param ending 게임이 엔딩으로 끝났으면 그 엔딩
 */
public record GameBoardResponse(
        GameStateResponse game,
        int deckRemaining,
        List<HandCard> hand,
        List<CharacterView> characters,
        List<String> executors,
        List<FixedEventView> fixedEvents,
        List<LogEntry> log,
        EndingView ending
) {
    /**
     * @param id 카드 인스턴스 ID (사용 요청에 쓴다)
     * @param targetId 이 명령의 대상 인물 ID (지급될 때 정해진다)
     * @param options 이 카드를 받아 주는 고정 사건과 그곳에서의 성공 확률
     */
    public record HandCard(
            Long id,
            String cardCode,
            String name,
            String description,
            DecreeType decreeType,
            Grade grade,
            Integer issuedDay,
            Integer deadlineDay,
            String targetId,
            List<EventOption> options
    ) {
    }

    /**
     * @param alreadyBroken 같은 종류·등급을 이미 깬 사건이면 true (여기서 쓰면 카드가 소모되지 않는다)
     * @param selfChance 책임자가 직접 처리할 때의 성공 확률(%). 판정이 없으면 null (항상 성공)
     * @param executorChances 수행 인물별 성공 확률(%). 판정이 없으면 비어 있다
     */
    public record EventOption(
            String eventId,
            boolean alreadyBroken,
            Integer selfChance,
            Map<String, Integer> executorChances
    ) {
    }

    public record CharacterView(
            String id,
            String name,
            String title,
            Position position,
            Grade grade,
            String factionName,
            CharacterStatus status
    ) {
    }

    public record FixedEventView(String id, String name, String description, List<ResolutionView> resolutions) {
    }

    /** @param checkStat 판정 능력치 (판정이 없으면 null) */
    public record ResolutionView(
            DecreeType decreeType,
            List<Grade> grades,
            String text,
            long cost,
            StatType checkStat,
            Integer difficulty
    ) {
    }

    public record LogEntry(int turn, String summary) {
    }

    public record EndingView(String id, String name, String description, EndingType type, EndReason reason, int finalTurn) {
    }
}
