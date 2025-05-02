import {useAuthStore} from '@/auth/auth.js'

const GATEWAY_BASE_URL = 'http://localhost:8085'

class SseService {
    constructor() {
        this.controllers = new Map()
        this.listeners = new Map()
    }

    async subscribe(prefix, topic, callback, retryDelay = 3000) {
        const authStore = useAuthStore()
        const token = authStore.token

        if (!token) {
            console.warn(`[SSE] No token for topic ${topic}`)
            return
        }

        if (!this.listeners.has(topic)) {
            this.listeners.set(topic, new Set())
        }
        this.listeners.get(topic).add(callback)

        if (this.controllers.has(topic)) return

        const encodedTopic = encodeURIComponent(topic)
        const url = `${GATEWAY_BASE_URL}/api/${prefix}/stream?topic=${encodedTopic}`

        const connect = async () => {
            const controller = new AbortController()
            const signal = controller.signal
            this.controllers.set(topic, controller)

            const decoder = new TextDecoder()
            let buffer = ''

            try {
                const response = await fetch(url, {
                    method: 'GET',
                    headers: {
                        Authorization: `Bearer ${authStore.token}`,
                    },
                    signal,
                })

                if (!response.ok) {
                    console.warn(`[SSE] Failed to connect to ${topic}: ${response.status}`)
                    this.controllers.delete(topic)
                    return
                }

                console.log(`[SSE] Connected to ${topic}`)

                const reader = response.body.getReader()

                while (true) {
                    const { value, done } = await reader.read().catch(err => {
                        if (err.name === 'AbortError') {
                            console.log(`[SSE] Stream aborted for ${topic}`)
                        } else {
                            console.error(`[SSE] Read error on ${topic}:`, err)
                        }
                        return { done: true }
                    })

                    if (done) break
                    if (!value) continue

                    buffer += decoder.decode(value, { stream: true })
                    const lines = buffer.split('\n')
                    buffer = lines.pop() // preserve incomplete line

                    for (const line of lines) {
                        if (line.startsWith('data:')) {
                            try {
                                const payload = JSON.parse(line.replace('data:', '').trim())
                                this.listeners.get(topic)?.forEach(cb => cb(payload))
                            } catch (e) {
                                console.warn(`[SSE] JSON parse error on ${topic}`, e)
                            }
                        }
                    }
                }
            } catch (err) {
                if (err.name !== 'AbortError') {
                    console.warn(`[SSE] Connection error for ${topic}:`, err)
                }
            } finally {
                console.log(`[SSE] Disconnected from ${topic}`)

                // Reconnect unless manually unsubscribed
                if (this.controllers.has(topic)) {
                    this.controllers.delete(topic)
                    console.log(`[SSE] Reconnecting to ${topic} in ${retryDelay}ms`)
                    setTimeout(() => this.subscribe(prefix, topic, callback, retryDelay), retryDelay)
                }
            }
        }

        await connect()
    }


    unsubscribe(topic, callback) {
        const set = this.listeners.get(topic)
        if (!set) return

        set.delete(callback)

        if (set.size === 0) {
            this.controllers.get(topic)?.abort()
            this.controllers.delete(topic)
            this.listeners.delete(topic)
        }
    }

    disconnectAll() {
        for (const [topic, controller] of this.controllers.entries()) {
            console.log(`[SSE] Disconnecting ${topic}`)
            controller.abort()
        }

        this.controllers.clear()
        this.listeners.clear()
    }
}

export default new SseService()
