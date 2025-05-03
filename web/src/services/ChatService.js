// import Stomp from 'stompjs';
// import {useAuthStore} from '@/auth/auth.js'
//
// class ChatService {
//     constructor() {
//         this.stompClient = null;
//         this.connected = false;
//         this.messageCallback = null;
//     }
//
//     connect() {
//         const authStore = useAuthStore()
//         const token = authStore.token;
//         if (!token) {
//             console.warn('[Chat] No token available');
//             return;
//         }
//
//         const socket = new WebSocket(`ws://localhost:8085/ws/chat?access_token=${token}`);
//         this.stompClient = Stomp.over(socket);
//
//         this.stompClient.connect(
//             { Authorization: `Bearer ${token}` },
//             () => {
//                 this.connected = true;
//                 console.log('[Chat] Connected');
//                 this.stompClient.subscribe('/user/queue/messages', (msg) => {
//                     if (this.messageCallback) {
//                         this.messageCallback(JSON.parse(msg.body));
//                     }
//                 });
//             },
//             (error) => {
//                 console.error('[Chat] STOMP connection error:', error);
//             }
//         );
//     }
//
//     onMessage(callback) {
//         this.messageCallback = callback;
//     }
//
//     send({ content, chatId = "6814bdda4281bf6e097682ab" }) {
//         if (this.connected && this.stompClient) {
//             this.stompClient.send('/app/send', {}, JSON.stringify({ content, chatId }));
//         } else {
//             console.warn('[Chat] Cannot send, not connected');
//         }
//     }
//
//     disconnect() {
//         if (this.stompClient) {
//             this.stompClient.disconnect(() => {
//                 console.log('[Chat] Disconnected');
//                 this.connected = false;
//             });
//         }
//     }
// }
//
// export default new ChatService();
