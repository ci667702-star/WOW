import { useEffect, useState } from 'react'
import { getCharacters } from '../api/client'
import type { Character, Grade, StatType } from '../api/client'
import { GRADE_LABEL, POSITION_LABEL, STAT_LABEL } from '../labels'

const GRADE_STYLE: Record<Grade, string> = {
  GOLD: 'border-gold text-gold',
  SILVER: 'border-paper-dim text-paper',
  BRONZE: 'border-amber-700 text-amber-600',
  STONE: 'border-stone-600 text-stone-400',
  PRESIDENT: 'border-cinnabar text-cinnabar',
}

interface Props {
  onBack: () => void
}

/** 인물 도감. 백엔드가 내려준 공개 정보만 그대로 보여준다. */
export default function CodexPage({ onBack }: Props) {
  const [characters, setCharacters] = useState<Character[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    getCharacters()
      .then(setCharacters)
      .catch((e: unknown) => setError(e instanceof Error ? e.message : '알 수 없는 오류'))
  }, [])

  return (
    <main className="mx-auto min-h-screen max-w-6xl px-4 py-8">
      <header className="mb-8 flex items-center justify-between gap-4">
        <div>
          <p className="text-xs tracking-[0.3em] text-paper-dim">玄龍水務公社</p>
          <h1 className="mt-1 text-3xl font-bold text-gold">인물 도감</h1>
        </div>
        <button
          type="button"
          onClick={onBack}
          className="rounded border border-gold/40 px-4 py-2 text-sm text-paper hover:border-gold hover:text-gold"
        >
          ← 돌아가기
        </button>
      </header>

      {error && (
        <p className="rounded border border-cinnabar/50 bg-ink-soft p-4 text-sm text-cinnabar">
          인물 목록을 불러오지 못했습니다. 백엔드가 실행 중인지 확인하세요. ({error})
        </p>
      )}
      {!error && !characters && <p className="text-sm text-paper-dim">불러오는 중…</p>}

      {characters && (
        <ul className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {characters.map((character) => (
            <li key={character.id}>
              <CharacterCard character={character} />
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}

function CharacterCard({ character }: { character: Character }) {
  const stats = Object.entries(character.stats) as [StatType, number][]

  return (
    <article className="flex h-full flex-col gap-4 rounded border border-gold/20 bg-ink-soft p-5">
      <header className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <h2 className="text-xl font-bold text-paper">{character.name}</h2>
          <p className="mt-1 text-sm text-paper-dim">
            {character.title} · {POSITION_LABEL[character.position]}
          </p>
        </div>
        <span className={`shrink-0 rounded border px-2 py-0.5 text-xs ${GRADE_STYLE[character.grade]}`}>
          {GRADE_LABEL[character.grade]}
        </span>
      </header>

      <p className="text-sm leading-relaxed text-paper/90">{character.background}</p>

      <dl className="grid grid-cols-[auto_1fr] gap-x-3 gap-y-1 text-sm">
        <dt className="text-paper-dim">파벌</dt>
        <dd>{character.factionName ?? '무소속'}</dd>
        <dt className="text-paper-dim">전문</dt>
        <dd>{character.expertise}</dd>
      </dl>

      <ul className="mt-auto grid grid-cols-2 gap-x-4 gap-y-2 border-t border-gold/10 pt-4">
        {stats.map(([stat, value]) => (
          <li key={stat} className="flex items-center gap-2 text-xs">
            <span className="w-8 shrink-0 text-paper-dim">{STAT_LABEL[stat]}</span>
            <span className="h-1.5 flex-1 overflow-hidden rounded bg-ink">
              <span className="block h-full rounded bg-gold/70" style={{ width: `${value}%` }} />
            </span>
            <span className="w-6 shrink-0 text-right tabular-nums">{value}</span>
          </li>
        ))}
      </ul>
    </article>
  )
}
