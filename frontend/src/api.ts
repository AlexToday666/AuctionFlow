const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080'

export type ReadAuction = {
  id: string
  title: string
  priceCurrent: string
  bidsCount: number
  endsIn: string
  status: string
}

export async function listAuctions(page = 0, size = 20) {
  const res = await fetch(`${API_BASE}/auctions?page=${page}&size=${size}`)
  if (!res.ok) throw new Error('Failed to load auctions')
  return res.json()
}

export function sseForAuction(id: string) {
  return new EventSource(`${API_BASE}/auctions/${id}/stream`)
}

