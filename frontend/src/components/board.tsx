// 보드 위의 말(카드·타일·토큰). 화면 표시만 하고 규칙은 서버 응답을 그대로 따른다.
import type { DragEvent, ReactNode } from 'react'
import type { BoardCharacter, DecreeResult, EventOption, FixedEvent, Grade, HandCard, Resolution } from '../api/client'
import { CHECK_STAT_LABEL, GRADE_LABEL, POSITION_LABEL } from '../labels'

/** 드래그로 옮기는 말의 종류. dataTransfer에 문자열로 싣는다. */
export const DECREE_DRAG = 'decree'
export const characterDrag = (id: string) => `char:${id}`

const GRADE_FRAME: Record<Grade, string> = {
  GOLD: 'border-gold text-gold',
  SILVER: 'border-slate-300 text-slate-200',
  BRONZE: 'border-amber-600 text-amber-500',
  STONE: 'border-stone-500 text-stone-400',
  PRESIDENT: 'border-cinnabar text-cinnabar',
}

/** "용백진(龍伯辰)" → "龍". 괄호 속 한자가 없으면 첫 글자 */
export function seal(name: string) {
  return name.match(/\((.)/)?.[1] ?? name.charAt(0)
}

export function GradeBadge({ grade }: { grade: Grade }) {
  return (
    <span className={`rounded-sm border px-1.5 py-px text-[11px] leading-tight ${GRADE_FRAME[grade]}`}>
      {GRADE_LABEL[grade]}
    </span>
  )
}

/** 총재가 내린 명령 카드. 끌어서 사건 타일에 놓는다. */
export function DecreeCardView({
  card,
  today,
  draggable,
  onDragStart,
  onDragEnd,
  compact = false,
}: {
  card: HandCard
  today: number
  draggable?: boolean
  onDragStart?: (e: DragEvent) => void
  onDragEnd?: () => void
  compact?: boolean
}) {
  const daysLeft = card.deadlineDay - today
  return (
    <div
      draggable={draggable}
      onDragStart={onDragStart}
      onDragEnd={onDragEnd}
      className={`relative flex shrink-0 flex-col overflow-hidden rounded-md border-2 bg-[linear-gradient(160deg,#2b1f17,#16110d)] shadow-[0_6px_18px_rgba(0,0,0,0.6)] ${GRADE_FRAME[card.grade]} ${compact ? 'h-24 w-[4.5rem]' : 'h-60 w-40'} ${draggable ? 'cursor-grab active:cursor-grabbing' : ''}`}
    >
      <div className="flex items-center justify-between px-2 pt-1.5 text-[11px]">
        <span>명령</span>
        <GradeBadge grade={card.grade} />
      </div>
      <div className={`flex flex-1 flex-col items-center justify-center ${compact ? 'gap-0' : 'gap-2'}`}>
        <span
          className={`flex items-center justify-center rounded-full border border-current font-bold ${compact ? 'h-9 w-9 text-xl' : 'h-16 w-16 text-4xl'}`}
        >
          {seal(card.name)}
        </span>
        {!compact && <span className="text-lg font-bold text-paper">{card.name}</span>}
      </div>
      {!compact && (
        <>
          <p className="px-3 text-center text-[11px] leading-snug text-paper/70">{card.description}</p>
          <p
            className={`mt-2 border-t border-current/30 py-1.5 text-center text-xs ${daysLeft <= 1 ? 'bg-cinnabar/20 text-cinnabar' : 'text-paper-dim'}`}
          >
            기한 {card.deadlineDay}일차 · {daysLeft <= 0 ? '오늘까지' : `${daysLeft}일 남음`}
          </p>
        </>
      )}
    </div>
  )
}

/** 인물 카드. 수행을 맡길 수 있으면 끌어서 사건 타일의 수행 칸에 놓는다. */
export function CharacterCard({
  character,
  role,
  draggable,
  selected,
  onClick,
  onDragStart,
  onDragEnd,
  compact = false,
}: {
  character: BoardCharacter
  role?: 'target' | 'president'
  draggable?: boolean
  selected?: boolean
  onClick?: () => void
  onDragStart?: (e: DragEvent) => void
  onDragEnd?: () => void
  compact?: boolean
}) {
  const dismissed = character.status === 'DISMISSED'
  return (
    <button
      type="button"
      draggable={draggable}
      onDragStart={onDragStart}
      onDragEnd={onDragEnd}
      onClick={onClick}
      disabled={!onClick}
      title={`${character.name} — ${character.title}`}
      className={`relative flex shrink-0 flex-col items-center overflow-hidden rounded-md border bg-[linear-gradient(170deg,#e8dfc8,#c9bb98)] text-ink shadow-[0_4px_12px_rgba(0,0,0,0.55)] transition ${compact ? 'h-24 w-[4.5rem] gap-0.5 pt-2' : 'h-36 w-24 gap-1 pt-3'} ${selected ? 'border-jade ring-2 ring-jade' : 'border-[#8a7a55]'} ${dismissed ? 'opacity-35 grayscale' : ''} ${draggable ? 'cursor-grab hover:-translate-y-1 active:cursor-grabbing' : ''} disabled:cursor-default`}
    >
      {role === 'target' && (
        <span className="absolute inset-x-0 top-0 bg-cinnabar py-px text-center text-[10px] font-bold text-paper">대상</span>
      )}
      {role === 'president' && (
        <span className="absolute inset-x-0 top-0 bg-ink py-px text-center text-[10px] font-bold text-gold">총재</span>
      )}
      <span
        className={`mt-2 flex items-center justify-center rounded-full border-2 border-ink/70 bg-ink/90 font-bold text-gold ${compact ? 'h-9 w-9 text-lg' : 'h-12 w-12 text-2xl'}`}
      >
        {seal(character.name)}
      </span>
      <span className={`font-bold leading-tight ${compact ? 'text-[11px]' : 'text-xs'}`}>
        {character.name.replace(/\(.*\)/, '')}
      </span>
      {!compact && (
        <>
          <span className="px-1 text-center text-[10px] leading-tight text-ink/70">{character.title}</span>
          <span className="mt-auto mb-1.5 flex items-center gap-1 text-[10px] text-ink/70">
            {POSITION_LABEL[character.position]} ·
            <span className="rounded-sm bg-ink px-1 text-gold">{GRADE_LABEL[character.grade]}</span>
          </span>
        </>
      )}
      {dismissed && (
        <span className="absolute inset-0 flex items-center justify-center text-sm font-bold text-cinnabar">퇴출</span>
      )}
    </button>
  )
}

/** 사건 타일. 명령 칸과 수행 칸이 있고, 명령을 받지 않는 사건은 어둡게 보인다. */
export function EventTile({
  event,
  option,
  resolution,
  decree,
  placed,
  executor,
  highlight,
  busy,
  today,
  onPlace,
  onDrop,
  onClearExecutor,
  onExecute,
}: {
  event: FixedEvent
  option?: EventOption
  resolution?: Resolution
  decree: HandCard | null
  placed: boolean
  executor: BoardCharacter | null
  highlight: boolean
  busy: boolean
  today: number
  onPlace: () => void
  onDrop: (data: string) => void
  onClearExecutor: () => void
  onExecute: () => void
}) {
  const accepts = Boolean(option)
  const chance = !option ? null : executor ? option.executorChances[executor.id] : option.selfChance

  return (
    <div
      onDragOver={(e) => accepts && e.preventDefault()}
      onDrop={(e) => {
        e.preventDefault()
        if (accepts) onDrop(e.dataTransfer.getData('text/plain'))
      }}
      className={`flex flex-col rounded-lg border bg-[linear-gradient(165deg,rgba(43,33,24,0.95),rgba(20,16,12,0.95))] p-3 shadow-[0_8px_24px_rgba(0,0,0,0.5)] transition ${placed ? 'border-gold' : accepts ? 'border-gold/40' : 'border-gold/10 opacity-45'} ${highlight && accepts && !placed ? 'ring-2 ring-gold/60' : ''}`}
    >
      <header className="mb-2 flex items-start justify-between gap-2">
        <h3 className="text-base font-bold text-gold">{event.name}</h3>
        {option?.alreadyBroken && (
          <span className="shrink-0 rounded-sm border border-cinnabar/60 px-1 text-[10px] text-cinnabar" title="여기서는 카드가 소모되지 않는다">
            이미 이행함
          </span>
        )}
      </header>
      <p className="mb-3 text-xs leading-snug text-paper/60">{event.description}</p>

      <div className="flex gap-3">
        <Slot label="명령" onClick={accepts && !placed ? onPlace : undefined}>
          {placed && decree ? <DecreeCardView card={decree} today={today} compact /> : accepts ? '놓기' : '받지 않음'}
        </Slot>
        <Slot label="수행" onClick={placed && executor ? onClearExecutor : undefined}>
          {placed ? executor ? <CharacterCard character={executor} compact /> : '직접' : ''}
        </Slot>
      </div>

      {resolution && (
        <div className="mt-3 border-t border-gold/15 pt-2 text-xs">
          <p className="text-paper/90">{resolution.text}</p>
          <p className="mt-0.5 text-paper-dim">
            {resolution.checkStat ? `${CHECK_STAT_LABEL[resolution.checkStat]} 판정 · 난이도 ${resolution.difficulty}` : '판정 없음'}
            {resolution.cost > 0 && ` · 예산 ${resolution.cost}`}
          </p>
        </div>
      )}

      {placed && (
        <div className="mt-3 flex items-center justify-between gap-2">
          <span className="text-sm">
            {chance == null ? (
              <span className="text-jade">반드시 이행</span>
            ) : (
              <>
                성공 확률 <span className="text-lg font-bold text-gold">{chance}%</span>
              </>
            )}
          </span>
          <button
            type="button"
            disabled={busy}
            onClick={onExecute}
            className="rounded border border-cinnabar bg-cinnabar/80 px-4 py-1.5 text-sm font-bold text-paper hover:bg-cinnabar disabled:opacity-50"
          >
            집행
          </button>
        </div>
      )}
    </div>
  )
}

function Slot({ label, children, onClick }: { label: string; children: ReactNode; onClick?: () => void }) {
  return (
    <div className="flex flex-col items-center gap-1">
      <button
        type="button"
        onClick={onClick}
        disabled={!onClick}
        className="flex h-24 w-[4.5rem] items-center justify-center rounded-md border border-dashed border-gold/30 bg-ink/50 text-[11px] text-paper-dim enabled:hover:border-gold enabled:hover:text-gold"
      >
        {children}
      </button>
      <span className="text-[10px] text-paper-dim">{label}</span>
    </div>
  )
}

/** 판정 결과. 주사위와 확률을 보여 주고 확인을 누르면 닫힌다. */
export function JudgmentOverlay({ result, onClose }: { result: DecreeResult; onClose: () => void }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 px-4" role="dialog" aria-modal="true">
      <div className="w-full max-w-md rounded-lg border border-gold/40 bg-[linear-gradient(165deg,#2b2118,#120f0c)] p-6 text-center shadow-2xl">
        <p className="text-xs tracking-[0.4em] text-paper-dim">判 定</p>
        <p className={`mt-3 text-5xl font-bold ${result.succeeded ? 'text-jade' : 'text-cinnabar'}`}>
          {result.succeeded ? '成' : '敗'}
        </p>
        <p className={`mt-1 text-lg font-bold ${result.succeeded ? 'text-jade' : 'text-cinnabar'}`}>
          {result.succeeded ? '성공' : '실패'}
        </p>
        {result.chance != null && result.roll != null && (
          <p className="mt-3 text-sm text-paper-dim">
            주사위 <span className="text-paper">{result.roll}</span> {result.succeeded ? '≤' : '>'} 확률{' '}
            <span className="text-paper">{result.chance}%</span>
          </p>
        )}
        <p className="mt-4 text-sm leading-relaxed text-paper/90">{result.summary}</p>
        <p className="mt-3 text-xs text-paper-dim">
          {result.cardConsumed ? '명령을 깼다. 총재가 다음 명령을 내린다.' : '이미 이 사건에서 같은 명령을 이행해, 카드는 손에 남았다.'}
        </p>
        <button
          type="button"
          onClick={onClose}
          className="mt-6 rounded border border-gold px-8 py-2 text-gold hover:bg-gold/10"
        >
          확인
        </button>
      </div>
    </div>
  )
}
