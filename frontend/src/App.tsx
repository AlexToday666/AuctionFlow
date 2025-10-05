import React, { useEffect, useState } from 'react'
import { listAuctions, sseForAuction, ReadAuction } from './api'

export default function App() {
  const [items, setItems] = useState<ReadAuction[]>([])
  const [selected, setSelected] = useState<ReadAuction | null>(null)
  const [events, setEvents] = useState<string[]>([])

  useEffect(() => {
    listAuctions().then((page) => setItems(page.content || [])).catch(console.error)
  }, [])

  useEffect(() => {
    if (!selected) return
    setEvents([])
    const es = sseForAuction(selected.id)
    const handler = (e: MessageEvent) => setEvents((prev) => [e.data, ...prev].slice(0, 50))
    es.addEventListener('bid-accepted', handler as any)
    es.addEventListener('bid-rejected', handler as any)
    es.addEventListener('auction-time-extended', handler as any)
    es.addEventListener('auction-finished', handler as any)
    es.addEventListener('message', handler as any)
    es.onerror = () => console.warn('SSE error')
    return () => es.close()
  }, [selected?.id])

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', padding: 16 }}>
      <h1>Auctions</h1>
      <div style={{ display: 'flex', gap: 24 }}>
        <div style={{ flex: 1 }}>
          <ul>
            {items.map((a) => (
              <li key={a.id} style={{ marginBottom: 8 }}>
                <button onClick={() => setSelected(a)}>
                  {a.title} — {a.priceCurrent} ({a.bidsCount} bids)
                </button>
              </li>
            ))}
          </ul>
        </div>
        <div style={{ flex: 2 }}>
          {selected ? (
            <AuctionView auction={selected} events={events} />
          ) : (
            <div>Select an auction</div>
          )}
        </div>
      </div>
    </div>
  )
}

function AuctionView({ auction, events }: { auction: ReadAuction; events: string[] }) {
  return (
    <div>
      <h2>{auction.title}</h2>
      <p>
        Current price: <b>{auction.priceCurrent}</b> | Bids: {auction.bidsCount} | Status: {auction.status}
      </p>
      <p>Ends at: {new Date(auction.endsIn).toLocaleString()}</p>
      <h3>Live events</h3>
      <pre style={{ maxHeight: 300, overflow: 'auto', background: '#f6f6f6', padding: 8 }}>
        {events.map((e, i) => (
          <div key={i}>{e}</div>
        ))}
      </pre>
    </div>
  )
}

