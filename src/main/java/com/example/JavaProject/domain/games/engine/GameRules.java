package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.domain.characters.entity.Position;
import com.example.JavaProject.global.enums.Grade;

/** 게임 규칙 상수와 판정 공식. 프론트엔드는 이 값을 계산하지 않고 서버 응답만 표시한다. */
public final class GameRules {

    /** 명령은 지급된 날을 포함해 7일 안에 해결해야 한다. 해결하면 바로 다음 명령이 지급된다. */
    public static final int DEADLINE_DAYS = 7;
    /** 수행 인물 없이 책임자가 직접 처리할 때 쓰는 능력치 */
    public static final int PLAYER_BASE_STAT = 40;
    public static final int MIN_CHANCE = 5;
    public static final int MAX_CHANCE = 95;
    /** 명령을 수행한 인물이 얻는 피로 */
    public static final int EXECUTOR_FATIGUE = 10;

    private GameRules() {
    }

    public static int deadlineFor(int issuedDay) {
        return issuedDay + DEADLINE_DAYS - 1;
    }

    /** 성공 확률(%) = 50 + (수행 능력치 - 난이도), 5~95 */
    public static int successChance(int stat, int difficulty) {
        return Math.clamp(50L + stat - difficulty, MIN_CHANCE, MAX_CHANCE);
    }

    /** 등급 순서. enum 선언 순서(ordinal)에 기대지 않고 명시한다. */
    public static int rank(Grade grade) {
        return switch (grade) {
            case STONE -> 1;
            case BRONZE -> 2;
            case SILVER -> 3;
            case GOLD -> 4;
            case PRESIDENT -> 5;
        };
    }

    /** 대상의 등급은 카드 등급과 같거나 높아야 한다. */
    public static boolean canTarget(Grade cardGrade, Grade targetGrade) {
        return rank(targetGrade) >= rank(cardGrade);
    }

    /** 직급이 바뀌면 등급도 그 직급의 기본 등급으로 바뀐다. */
    public static Grade gradeOf(Position position) {
        return switch (position) {
            case STAFF -> Grade.STONE;
            case ASSISTANT_MANAGER -> Grade.BRONZE;
            case MANAGER -> Grade.SILVER;
            case DIRECTOR -> Grade.GOLD;
            case PRESIDENT -> Grade.PRESIDENT;
        };
    }
}
