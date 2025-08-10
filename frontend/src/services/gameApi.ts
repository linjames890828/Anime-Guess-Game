import type { Game, AnswerRequest } from '@/types/game'

const API_BASE_URL = 'http://localhost:8080/api'

export class GameApiService {
  private static async request<T>(url: string, options: RequestInit = {}): Promise<T> {
    const response = await fetch(`${API_BASE_URL}${url}`, {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
      ...options,
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    return response.json()
  }

  static async startNewGame(): Promise<Game> {
    return this.request<Game>('/games/start', {
      method: 'POST',
    })
  }

  static async getGame(gameId: number): Promise<Game> {
    return this.request<Game>(`/games/${gameId}`)
  }

  static async revealMoreImage(gameId: number): Promise<Game> {
    return this.request<Game>(`/games/${gameId}/reveal`, {
      method: 'POST',
    })
  }

  static async submitAnswer(gameId: number, answer: string): Promise<Game> {
    const request: AnswerRequest = { answer }
    return this.request<Game>(`/games/${gameId}/answer`, {
      method: 'POST',
      body: JSON.stringify(request),
    })
  }
}