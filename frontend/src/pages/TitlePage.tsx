import { useEffect, useState } from 'react'
import { createGame, errorMessage, getBoard, getHealth } from '../api/client'

type ServerStatus = 'checking' | 'up' | 'down'

interface Props {
  onOpenCodex: () => void
  onEnterGame: () => void
}

const MENU_BUTTON =
  'rounded border border-gold/60 bg-ink-soft py-3 text-paper hover:border-gold hover:text-gold disabled:border-gold/20 disabled:text-paper-dim disabled:hover:text-paper-dim'

export default function TitlePage({ onOpenCodex, onEnterGame }: Props) {
  const [status, setStatus] = useState<ServerStatus>('checking')
  const [hasActiveGame, setHasActiveGame] = useState(false)
  const [name, setName] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    getHealth()
      .then(() => setStatus('up'))
      .catch(() => setStatus('down'))
    getBoard()
      .then((board) => setHasActiveGame(board.game.status === 'IN_PROGRESS'))
      .catch(() => setHasActiveGame(false))
  }, [])

  const startGame = async () => {
    setBusy(true)
    setError(null)
    try {
      await createGame(name.trim() || '이름 없는 수문장')
      onEnterGame()
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-10 px-4">
      <header className="text-center">
        <p className="text-sm tracking-[0.4em] text-paper-dim">玄龍水務公社</p>
        <h1 className="mt-3 text-5xl font-bold text-gold">수문장</h1>
        <p className="mt-2 text-sm tracking-[0.3em] text-paper-dim">WARDEN OF WATERS</p>
      </header>

      <nav className="flex w-full max-w-xs flex-col gap-3">
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          maxLength={50}
          placeholder="수문장의 이름"
          aria-label="수문장의 이름"
          className="rounded border border-gold/30 bg-ink px-3 py-2 text-center text-paper placeholder:text-paper-dim/60 focus:border-gold focus:outline-none"
        />
        <button type="button" onClick={startGame} disabled={busy || status !== 'up'} className={MENU_BUTTON}>
          새 게임
        </button>
        <button type="button" onClick={onEnterGame} disabled={!hasActiveGame} className={MENU_BUTTON}>
          이어하기
        </button>
        <button type="button" disabled className={MENU_BUTTON}>
          설정 <span className="text-xs">(준비 중)</span>
        </button>
        <button type="button" onClick={onOpenCodex} className={MENU_BUTTON}>
          도감
        </button>
        {error && <p className="text-center text-sm text-cinnabar">{error}</p>}
      </nav>

      <footer className="text-xs text-paper-dim">
        서버 연결:{' '}
        {status === 'checking' && '확인 중…'}
        {status === 'up' && <span className="text-jade">정상</span>}
        {status === 'down' && <span className="text-cinnabar">실패 — 백엔드가 실행 중인지 확인하세요</span>}
      </footer>
    </main>
  )
}
