// 백엔드 Enum 값을 화면에 표시할 한글 이름으로 바꾼다. 표시용일 뿐이고 규칙·판정에는 쓰지 않는다.
import type { CheckStat, EndReason, Grade, Position, StatType } from './api/client'

export const POSITION_LABEL: Record<Position, string> = {
  STAFF: '직원',
  ASSISTANT_MANAGER: '대리',
  MANAGER: '관리자',
  DIRECTOR: '임원',
  PRESIDENT: '총재',
}

export const GRADE_LABEL: Record<Grade, string> = {
  GOLD: '금',
  SILVER: '은',
  BRONZE: '동',
  STONE: '돌',
  PRESIDENT: '총재',
}

export const STAT_LABEL: Record<StatType, string> = {
  VITALITY: '체력',
  CHARISMA: '매력',
  WISDOM: '지혜',
  STEALTH: '은밀',
  COMBAT: '전투',
  SOCIAL: '사교',
  SURVIVAL: '생존',
  MAGIC: '마력',
}

export const CHECK_STAT_LABEL: Record<CheckStat, string> = {
  ...STAT_LABEL,
  POLITICS: '정치력',
  LEADERSHIP: '통솔력',
  ADMINISTRATION: '행정력',
  INTELLIGENCE: '정보력',
}

export const END_REASON_LABEL: Record<EndReason, string> = {
  GOAL_ACHIEVED: '목표 달성',
  DISMISSED: '해임',
  COUP: '정변',
  COLLAPSE: '조직 붕괴',
  DECK_EXHAUSTED: '모든 명령 이행 후 최종 판정',
  DEADLINE_MISSED: '명령 기한 초과',
}
