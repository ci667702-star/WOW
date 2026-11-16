import { useState } from 'react'
import CodexPage from './pages/CodexPage'
import GamePage from './pages/GamePage'
import TitlePage from './pages/TitlePage'

type Page = 'title' | 'codex' | 'game'

export default function App() {
  const [page, setPage] = useState<Page>('title')

  if (page === 'codex') {
    return <CodexPage onBack={() => setPage('title')} />
  }
  if (page === 'game') {
    return <GamePage onExit={() => setPage('title')} />
  }
  return <TitlePage onOpenCodex={() => setPage('codex')} onEnterGame={() => setPage('game')} />
}
