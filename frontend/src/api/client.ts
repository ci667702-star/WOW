// 백엔드 API 호출 공통 함수. 게임 규칙·판정은 모두 백엔드가 처리하고, 여기서는 요청과 응답 해석만 한다.

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

/** 백엔드 global/response/ResultDto 와 같은 형식 */
export interface ResultDto<T> {
  success: boolean
  code: number
  errorCode?: string
  msg: string
  data?: T
}

export class ApiError extends Error {
  readonly code: number
  readonly errorCode: string | undefined

  constructor(code: number, errorCode: string | undefined, message: string) {
    super(message)
    this.code = code
    this.errorCode = errorCode
  }
}

export async function apiRequest<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })
  const body = (await response.json()) as ResultDto<T>
  if (!body.success) {
    throw new ApiError(body.code, body.errorCode, body.msg)
  }
  return body.data as T
}

export const getHealth = () => apiRequest<string>('/api/health')

export type Position = 'STAFF' | 'ASSISTANT_MANAGER' | 'MANAGER' | 'DIRECTOR' | 'PRESIDENT'
export type Grade = 'GOLD' | 'SILVER' | 'BRONZE' | 'STONE' | 'PRESIDENT'
/** 공개 능력치만 내려온다. 비공개 능력치(정치력 등)는 백엔드가 응답에서 뺀다. */
export type StatType =
  | 'VITALITY'
  | 'CHARISMA'
  | 'WISDOM'
  | 'STEALTH'
  | 'COMBAT'
  | 'SOCIAL'
  | 'SURVIVAL'
  | 'MAGIC'

/** 백엔드 domain/characters/dto/CharacterResponse 와 같은 형식 */
export interface Character {
  id: string
  name: string
  title: string
  position: Position
  grade: Grade
  department: string
  factionId?: string | null
  factionName?: string | null
  background: string
  expertise: string
  stats: Partial<Record<StatType, number>>
}

export const getCharacters = () => apiRequest<Character[]>('/api/v1/characters')

// ---------------------------------------------------------------- 게임 진행

export type DecreeType = 'PURGE' | 'APPEASE' | 'CONSCRIPT' | 'SEIZE'
/** 판정에는 비공개 능력치도 쓰인다 */
export type CheckStat = StatType | 'POLITICS' | 'LEADERSHIP' | 'ADMINISTRATION' | 'INTELLIGENCE'
export type EndReason =
  | 'GOAL_ACHIEVED'
  | 'DISMISSED'
  | 'COUP'
  | 'COLLAPSE'
  | 'DECK_EXHAUSTED'
  | 'DEADLINE_MISSED'

export interface Indicators {
  imperialTrust: number
  staffSupport: number
  organizationControl: number
  publicReputation: number
  budget: number
  staffFatigue: number
  organizationDiscontent: number
}

/** 백엔드 domain/games/dto/GameStateResponse */
export interface GameState {
  id: number
  playerName: string
  status: 'IN_PROGRESS' | 'FINISHED'
  turn: number
  day: number
  indicators: Indicators
}

/** 이 명령을 받아 주는 사건과 그곳에서의 성공 확률. 확률이 null이면 판정 없이 반드시 이행된다. */
export interface EventOption {
  eventId: string
  alreadyBroken: boolean
  selfChance?: number | null
  executorChances: Record<string, number>
}

/** 대상과 쓸 수 있는 사건·확률은 서버가 정해서 내려준다. */
export interface HandCard {
  id: number
  cardCode: string
  name: string
  description: string
  decreeType: DecreeType
  grade: Grade
  issuedDay: number
  deadlineDay: number
  targetId: string
  options: EventOption[]
}

export interface BoardCharacter {
  id: string
  name: string
  title: string
  position: Position
  grade: Grade
  factionName?: string | null
  status: 'ACTIVE' | 'DISMISSED'
}

export interface Resolution {
  decreeType: DecreeType
  grades: Grade[]
  text: string
  cost: number
  checkStat?: CheckStat | null
  difficulty?: number | null
}

export interface FixedEvent {
  id: string
  name: string
  description: string
  resolutions: Resolution[]
}

export interface Ending {
  id: string
  name: string
  description: string
  type: 'VICTORY' | 'DEFEAT'
  reason: EndReason
  finalTurn: number
}

/** 백엔드 domain/games/dto/GameBoardResponse */
export interface GameBoard {
  game: GameState
  deckRemaining: number
  hand: HandCard[]
  characters: BoardCharacter[]
  executors: string[]
  fixedEvents: FixedEvent[]
  log: { turn: number; summary: string }[]
  ending?: Ending | null
}

export interface DecreeResult {
  succeeded: boolean
  cardConsumed: boolean
  chance?: number | null
  roll?: number | null
  summary: string
  endingId?: string | null
}

export const getBoard = () => apiRequest<GameBoard>('/api/v1/games/board')

export const createGame = (playerName: string) =>
  apiRequest<GameState>('/api/v1/games', { method: 'POST', body: JSON.stringify({ playerName }) })

export const nextDay = () => apiRequest<GameState>('/api/v1/games/nextday', { method: 'POST' })

export const abandonGame = () => apiRequest<GameState>('/api/v1/games/abandon', { method: 'POST' })

export const executeDecree = (cardId: number, body: { eventId: string; executorId: string | null }) =>
  apiRequest<DecreeResult>(`/api/v1/cards/${cardId}/use`, { method: 'POST', body: JSON.stringify(body) })

export const errorMessage = (e: unknown) => (e instanceof Error ? e.message : '알 수 없는 오류')
