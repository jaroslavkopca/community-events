import Stomp from 'stompjs';
import {useAuthStore} from '@/auth/auth.js'

class ChatService {
    constructor() {
        this.stompClient = null;
        this.connected = false;
    }

    connect(onMessageReceived) {
        const authStore = useAuthStore()
        const token = authStore.token;
        if (!token) {
            console.warn('[Chat] No token available');
            return;
        }

        const socket = new WebSocket(`ws://localhost:8085/ws/chat?access_token=${token}`);
        this.stompClient = Stomp.over(socket);

        this.stompClient.connect(
            { Authorization: `Bearer ${token}` },
            () => {
                this.connected = true;
                console.log('[Chat] Connected');
                this.stompClient.subscribe('/topic/messages', (msg) => {
                    onMessageReceived(JSON.parse(msg.body));
                });
            },
            (error) => {
                console.error('[Chat] STOMP connection error:', error);
            }
        );
    }

    sendMessage(content) {
        if (this.connected && this.stompClient) {
            this.stompClient.send('/app/send', {}, JSON.stringify({ content }));
        } else {
            console.warn('[Chat] Cannot send, not connected');
        }
    }

    disconnect() {
        if (this.stompClient) {
            this.stompClient.disconnect(() => {
                console.log('[Chat] Disconnected');
                this.connected = false;
            });
        }
    }
}

export default new ChatService();
