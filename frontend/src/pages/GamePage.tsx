import { useCallback, useEffect, useState } from 'react'
import { abandonGame, errorMessage, executeDecree, getBoard, nextDay } from '../api/client'
import type { BoardCharacter, DecreeResult, GameBoard, HandCard, Indicators } from '../api/client'
import {
  CharacterCard,
  DECREE_DRAG,
  DecreeCardView,
  EventTile,
  JudgmentOverlay,
  characterDrag,
} from '../components/board'
import { END_REASON_LABEL } from '../labels'

interface Props {
  onExit: () => void
}

const TABLE =
  'min-h-screen bg-[radial-gradient(ellipse_at_50%_0%,#3a2a1c_0%,#1b1510_55%,#0d0b09_100%)] text-paper'
const BUTTON =
  'rounded border border-gold/50 bg-ink/40 px-3 py-1.5 text-sm text-paper hover:border-gold hover:text-gold disabled:border-gold/20 disabled:text-paper-dim'

/** 인게임 보드. 규칙 판정은 모두 서버가 하고, 여기서는 말을 놓고 집행 요청만 보낸다. */
export default function GamePage({ onExit }: Props) {
  const [board, setBoard] = useState<GameBoard | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [result, setResult] = useState<DecreeResult | null>(null)

  useEffect(() => {
    getBoard()
      .then(setBoard)
      .catch((e: unknown) => setError(errorMessage(e)))
  }, [])

  const run = useCallback(async (action: () => Promise<unknown>) => {
    setBusy(true)
    setError(null)
    try {
      await action()
      setBoard(await getBoard())
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setBusy(false)
    }
  }, [])

  if (!board) {
    return (
      <main className={`${TABLE} px-4 py-8 text-sm`}>
        {error ? <p className="text-cinnabar">게임을 불러오지 못했습니다. ({error})</p> : '불러오는 중…'}
      </main>
    )
  }

  const overlay = result && <JudgmentOverlay result={result} onClose={() => setResult(null)} />

  if (board.game.status === 'FINISHED') {
    return (
      <>
        <EndingScreen board={board} onExit={onExit} />
        {overlay}
      </>
    )
  }

  const card = board.hand[0] ?? null

  return (
    <main className={TABLE}>
      <TopBar
        board={board}
        busy={busy}
        onNextDay={() => run(nextDay)}
        onAbandon={() => window.confirm('이 게임을 포기할까요?') && run(abandonGame)}
        onExit={onExit}
      />
      {error && (
        <p className="mx-4 mb-3 rounded border border-cinnabar/50 bg-ink/60 p-3 text-sm text-cinnabar">{error}</p>
      )}
      <BoardTable
        key={card?.id ?? 'empty'}
        board={board}
        card={card}
        busy={busy}
        onExecute={(eventId, executorId) =>
          card && run(async () => setResult(await executeDecree(card.id, { eventId, executorId })))
        }
      />
      {overlay}
    </main>
  )
}

function TopBar({
  board,
  busy,
  onNextDay,
  onAbandon,
  onExit,
}: {
  board: GameBoard
  busy: boolean
  onNextDay: () => void
  onAbandon: () => void
  onExit: () => void
}) {
  const { game } = board
  return (
    <header className="flex flex-wrap items-center justify-between gap-4 px-4 py-4">
      <div className="flex items-center gap-4">
        <div className="flex h-16 w-16 flex-col items-center justify-center rounded-full border-2 border-gold bg-ink/70 shadow-lg">
          <span className="text-2xl font-bold leading-none text-gold">{game.day}</span>
          <span className="text-[10px] text-paper-dim">일차</span>
        </div>
        <div>
          <p className="text-xs tracking-[0.3em] text-paper-dim">玄龍水務公社</p>
          <p className="text-lg font-bold">{game.playerName}</p>
        </div>
      </div>

      <IndicatorTokens indicators={game.indicators} />

      <div className="flex gap-2">
        <button type="button" disabled={busy} onClick={onNextDay} className={BUTTON}>
          하루를 보낸다 ⌛
        </button>
        <button type="button" disabled={busy} onClick={onAbandon} className={BUTTON}>
          포기
        </button>
        <button type="button" onClick={onExit} className={BUTTON}>
          타이틀
        </button>
      </div>
    </header>
  )
}

/** 공개 지표만 보여 준다. 황실 신임도·직원 지지도·조직 장악력은 비공개다. */
function IndicatorTokens({ indicators }: { indicators: Indicators }) {
  const tokens: [string, string, number | string][] = [
    ['평', '대외 평판', indicators.publicReputation],
    ['錢', '예산', indicators.budget],
    ['疲', '직원 피로도', indicators.staffFatigue],
    ['怨', '조직 불만도', indicators.organizationDiscontent],
  ]
  return (
    <ul className="flex flex-wrap gap-2">
      {tokens.map(([mark, label, value]) => (
        <li
          key={label}
          title={label}
          className="flex items-center gap-2 rounded-full border border-gold/30 bg-ink/60 py-1 pr-3 pl-1"
        >
          <span className="flex h-7 w-7 items-center justify-center rounded-full bg-gold/15 text-sm text-gold">{mark}</span>
          <span className="flex flex-col leading-tight">
            <span className="text-[10px] text-paper-dim">{label}</span>
            <span className="text-sm font-bold tabular-nums">{value}</span>
          </span>
        </li>
      ))}
    </ul>
  )
}

/** 말을 놓는 상태(어느 사건에 명령을 놓았는지, 누구에게 수행을 맡겼는지)는 명령 카드가 바뀌면 초기화된다. */
function BoardTable({
  board,
  card,
  busy,
  onExecute,
}: {
  board: GameBoard
  card: HandCard | null
  busy: boolean
  onExecute: (eventId: string, executorId: string | null) => void
}) {
  const [placedEventId, setPlacedEventId] = useState<string | null>(null)
  const [executorId, setExecutorId] = useState<string | null>(null)
  const [dragging, setDragging] = useState(false)

  const characterById = (id: string | null) => board.characters.find((c) => c.id === id) ?? null
  const target = card ? characterById(card.targetId) : null
  const executorIds = new Set(board.executors.filter((id) => id !== card?.targetId))

  const dropOnTile = (eventId: string, data: string) => {
    if (data === DECREE_DRAG) {
      setPlacedEventId(eventId)
    } else if (data.startsWith('char:') && executorIds.has(data.slice(5))) {
      setPlacedEventId(eventId)
      setExecutorId(data.slice(5))
    }
  }

  const role = (c: BoardCharacter) =>
    c.id === card?.targetId ? 'target' : c.position === 'PRESIDENT' ? 'president' : undefined

  return (
    <div className="grid gap-5 px-4 pb-6 lg:grid-cols-[220px_1fr]">
      <aside className="flex flex-col gap-4">
        <h2 className="text-sm tracking-[0.3em] text-paper-dim">총재의 명령</h2>
        {card && target ? (
          <div className="flex flex-col items-center gap-3">
            <DecreeCardView
              card={card}
              today={board.game.day}
              draggable
              onDragStart={(e) => {
                e.dataTransfer.setData('text/plain', DECREE_DRAG)
                setDragging(true)
              }}
              onDragEnd={() => setDragging(false)}
            />
            <div className="flex items-center gap-3">
              <span className="text-xs text-paper-dim">대상 →</span>
              <CharacterCard character={target} role="target" />
            </div>
          </div>
        ) : (
          <p className="text-sm text-paper-dim">손에 든 명령이 없다.</p>
        )}

        <DeckStack count={board.deckRemaining} />
        <LogPanel log={board.log} />
      </aside>

      <section className="flex flex-col gap-3">
        <p className="text-xs text-paper-dim">
          명령 카드를 사건 위에 놓고(또는 사건의 명령 칸을 누르고), 맡길 인물을 수행 칸에 놓은 뒤 집행한다. 아무도 맡기지 않으면
          직접 처리한다.
        </p>
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {board.fixedEvents.map((event) => {
            const option = card?.options.find((o) => o.eventId === event.id)
            return (
              <EventTile
                key={event.id}
                event={event}
                option={option}
                resolution={option && event.resolutions.find((r) => r.decreeType === card?.decreeType)}
                decree={card}
                placed={placedEventId === event.id}
                executor={placedEventId === event.id ? characterById(executorId) : null}
                highlight={dragging}
                busy={busy}
                today={board.game.day}
                onPlace={() => setPlacedEventId(event.id)}
                onDrop={(data) => dropOnTile(event.id, data)}
                onClearExecutor={() => setExecutorId(null)}
                onExecute={() => onExecute(event.id, executorId)}
              />
            )
          })}
        </div>
      </section>

      <footer className="lg:col-span-2">
        <h2 className="mb-2 text-sm tracking-[0.3em] text-paper-dim">
          인물 {placedEventId ? '— 눌러서 수행을 맡긴다' : ''}
        </h2>
        <div className="flex gap-3 overflow-x-auto pt-2 pb-3">
          {board.characters.map((c) => {
            const canExecute = executorIds.has(c.id)
            return (
              <CharacterCard
                key={c.id}
                character={c}
                role={role(c)}
                selected={c.id === executorId}
                draggable={canExecute}
                onDragStart={(e) => {
                  e.dataTransfer.setData('text/plain', characterDrag(c.id))
                  setDragging(true)
                }}
                onDragEnd={() => setDragging(false)}
                onClick={
                  canExecute && placedEventId ? () => setExecutorId((prev) => (prev === c.id ? null : c.id)) : undefined
                }
              />
            )
          })}
        </div>
      </footer>
    </div>
  )
}

function DeckStack({ count }: { count: number }) {
  return (
    <div className="flex items-center gap-4">
      <div className="relative h-20 w-14">
        {Array.from({ length: Math.min(count, 3) }, (_, i) => (
          <span
            key={i}
            className="absolute h-20 w-14 rounded-md border border-gold/40 bg-[repeating-linear-gradient(45deg,#2b1f17_0_6px,#221912_6px_12px)]"
            style={{ left: i * 3, top: -i * 3 }}
          />
        ))}
      </div>
      <p className="text-sm text-paper-dim">
        남은 명령 <span className="text-lg font-bold text-paper">{count}</span>장
      </p>
    </div>
  )
}

function LogPanel({ log }: { log: GameBoard['log'] }) {
  return (
    <div className="rounded-md border border-gold/15 bg-ink/50 p-3">
      <h2 className="mb-2 text-sm tracking-[0.3em] text-paper-dim">기록</h2>
      {log.length === 0 ? (
        <p className="text-xs text-paper-dim">아직 기록이 없다.</p>
      ) : (
        <ol className="flex max-h-72 flex-col gap-2 overflow-y-auto pr-1 text-xs">
          {log.map((entry, i) => (
            <li key={i} className="leading-snug">
              <span className="mr-1 text-paper-dim">{entry.turn}일</span>
              <span className="text-paper/85">{entry.summary}</span>
            </li>
          ))}
        </ol>
      )}
    </div>
  )
}

function EndingScreen({ board, onExit }: { board: GameBoard; onExit: () => void }) {
  const { ending, game } = board
  return (
    <main className={`${TABLE} flex flex-col items-center justify-center gap-6 px-4 py-10`}>
      {ending ? (
        <header className="max-w-xl text-center">
          <p className={`text-sm tracking-[0.4em] ${ending.type === 'VICTORY' ? 'text-jade' : 'text-cinnabar'}`}>
            {ending.type === 'VICTORY' ? '승리' : '패배'} · {END_REASON_LABEL[ending.reason]}
          </p>
          <h1 className="mt-3 text-4xl font-bold text-gold">{ending.name}</h1>
          <p className="mt-4 leading-relaxed text-paper/90">{ending.description}</p>
          <p className="mt-3 text-sm text-paper-dim">
            {game.playerName} · {ending.finalTurn}일차에 끝남
          </p>
        </header>
      ) : (
        <header className="text-center">
          <h1 className="text-3xl font-bold text-paper-dim">포기한 게임</h1>
          <p className="mt-3 text-sm text-paper-dim">
            {game.playerName} · {game.day}일차에 그만두었다
          </p>
        </header>
      )}
      <IndicatorTokens indicators={game.indicators} />
      <div className="w-full max-w-xl">
        <LogPanel log={board.log.slice(0, 8)} />
      </div>
      <button type="button" onClick={onExit} className={`${BUTTON} px-6 py-2`}>
        타이틀로
      </button>
    </main>
  )
}
