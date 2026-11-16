package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.entity.PoliticalState;
import com.example.JavaProject.domain.characters.entity.StatType;
import com.example.JavaProject.domain.facilities.entity.Facilities;
import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.domain.games.entity.CompanyIndicators;

/**
 * 조건·효과의 key 문자열을 엔티티 값에 연결한다. 값을 쓸 때 범위를 보정한다.
 * 쓸 수 있는 key는 GameDataValidator가 앱 시작 시 미리 검증하므로, 여기서 모르는 key는 프로그램 오류다.
 */
final class StateAccess {

    private StateAccess() {
    }

    static long read(CompanyIndicators c, String key) {
        return switch (key) {
            case "IMPERIAL_TRUST" -> c.getImperialTrust();
            case "STAFF_SUPPORT" -> c.getStaffSupport();
            case "ORGANIZATION_CONTROL" -> c.getOrganizationControl();
            case "PUBLIC_REPUTATION" -> c.getPublicReputation();
            case "BUDGET" -> c.getBudget();
            case "STAFF_FATIGUE" -> c.getStaffFatigue();
            case "ORGANIZATION_DISCONTENT" -> c.getOrganizationDiscontent();
            default -> throw unknown("COMPANY", key);
        };
    }

    static void write(CompanyIndicators c, String key, long value) {
        switch (key) {
            case "IMPERIAL_TRUST" -> c.setImperialTrust(percent(value));
            case "STAFF_SUPPORT" -> c.setStaffSupport(percent(value));
            case "ORGANIZATION_CONTROL" -> c.setOrganizationControl(percent(value));
            case "PUBLIC_REPUTATION" -> c.setPublicReputation(percent(value));
            case "BUDGET" -> c.setBudget(Math.max(0, value));
            case "STAFF_FATIGUE" -> c.setStaffFatigue(percent(value));
            case "ORGANIZATION_DISCONTENT" -> c.setOrganizationDiscontent(percent(value));
            default -> throw unknown("COMPANY", key);
        }
    }

    static long read(Characters character, String key) {
        PoliticalState s = character.getPoliticalState();
        return switch (key) {
            case "LOYALTY" -> s.getLoyalty();
            case "INFLUENCE" -> s.getInfluence();
            case "AMBITION" -> s.getAmbition();
            case "DISCONTENT" -> s.getDiscontent();
            case "FATIGUE" -> s.getFatigue();
            case "PLAYER_RELATION" -> s.getPlayerRelation();
            default -> character.getStats().getOrDefault(StatType.valueOf(key), 0);
        };
    }

    static void write(Characters character, String key, long value) {
        PoliticalState s = character.getPoliticalState();
        switch (key) {
            case "LOYALTY" -> s.setLoyalty(percent(value));
            case "INFLUENCE" -> s.setInfluence(percent(value));
            case "AMBITION" -> s.setAmbition(percent(value));
            case "DISCONTENT" -> s.setDiscontent(percent(value));
            case "FATIGUE" -> s.setFatigue(percent(value));
            case "PLAYER_RELATION" -> s.setPlayerRelation(relation(value));
            default -> character.getStats().put(StatType.valueOf(key), percent(value));
        }
    }

    static long read(Factions faction, String key) {
        return switch (key) {
            case "INFLUENCE" -> faction.getInfluence();
            case "ATTITUDE" -> faction.getAttitude();
            default -> throw unknown("FACTION", key);
        };
    }

    static void write(Factions faction, String key, long value) {
        switch (key) {
            case "INFLUENCE" -> faction.setInfluence(percent(value));
            case "ATTITUDE" -> faction.setAttitude(relation(value));
            default -> throw unknown("FACTION", key);
        }
    }

    static long read(Facilities facility, String key) {
        if (!"DURABILITY".equals(key)) {
            throw unknown("FACILITY", key);
        }
        return facility.getDurability();
    }

    static void write(Facilities facility, String key, long value) {
        if (!"DURABILITY".equals(key)) {
            throw unknown("FACILITY", key);
        }
        facility.setDurability(percent(value));
    }

    /** 0~100 */
    static int percent(long value) {
        return Math.clamp(value, 0, 100);
    }

    /** -100~100 */
    static int relation(long value) {
        return Math.clamp(value, -100, 100);
    }

    private static IllegalStateException unknown(String target, String key) {
        return new IllegalStateException(target + "에 쓸 수 없는 key: " + key);
    }
}
