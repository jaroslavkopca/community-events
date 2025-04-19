import {useAuthStore} from '@/auth/auth.js'

const GATEWAY_BASE_URL = 'http://localhost:8085'

class SseService {
    constructor() {
        this.controllers = new Map()
        this.listeners = new Map()
    }

    /**
     * Subscribe to a topic via SSE using Authorization header.
     */
    async subscribe(prefix, topic, callback) {
        const authStore = useAuthStore()
        const token = authStore.token

        if (!token) {
            console.warn(`[SSE] No token available for topic ${topic}`)
            return
        }

        if (this.controllers.has(topic)) return

        const encodedTopic = encodeURIComponent(topic)
        const url = `${GATEWAY_BASE_URL}/api/${prefix}/stream?topic=${encodedTopic}`

        const controller = new AbortController()
        const signal = controller.signal

        const decoder = new TextDecoder()
        let buffer = ''

        try {
            const response = await fetch(url, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${token}`,
                },
                signal,
            })

            if (!response.ok) {
                console.warn(`[SSE] Failed to connect to ${topic}: ${response.status}`)
                return
            }

            console.log(`[SSE] Connected to ${topic} via fetch()`)

            const reader = response.body.getReader()

            const read = async () => {
                while (true) {
                    const { value, done } = await reader.read()
                    if (done) break

                    buffer += decoder.decode(value, { stream: true })

                    let lines = buffer.split('\n')
                    buffer = lines.pop() // keep last partial line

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

                console.log(`[SSE] Disconnected from ${topic}`)
            }

            read()
            this.controllers.set(topic, controller)
            this.listeners.set(topic, new Set([callback]))
        } catch (err) {
            console.warn(`[SSE] Error connecting to ${topic}`, err)
        }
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
        for (const ctrl of this.controllers.values()) ctrl.abort()
        this.controllers.clear()
        this.listeners.clear()
    }
}

export default new SseService()
