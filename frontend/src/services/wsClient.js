import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const WS_URL = import.meta.env.VITE_WS_URL || (import.meta.env.DEV ? 'http://localhost:8080/ws' : '/ws');

/**
 * Creates a STOMP client with JWT auth headers and exponential backoff reconnect.
 */
export function createStompClient({ token, onStatusChange, onConnect }) {
  let retryAttempt = 0;

  const client = new Client({
    webSocketFactory: () => new SockJS(WS_URL),
    connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
    reconnectDelay: 0, // We manage exponential backoff manually via onWebSocketClose
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    onConnect: () => {
      retryAttempt = 0;
      onStatusChange?.('CONNECTED');
      onConnect?.(client);
    },
    onStompError: () => {
      onStatusChange?.('OFFLINE');
    },
    onWebSocketClose: () => {
      retryAttempt += 1;
      onStatusChange?.('RECONNECTING');
      const delayMs = Math.min(1000 * Math.pow(2, retryAttempt - 1), 15000);
      setTimeout(() => {
        if (client && !client.active) return;
        client.reconnectDelay = delayMs;
      }, 0);
    },
  });

  client.reconnectDelay = 2000;
  return client;
}

/**
 * Merges incoming balls with existing list, removes duplicates by sequenceNumber,
 * and returns them sorted newest-first for the UI feed.
 */
export function mergeBallsDescending(existing, incoming) {
  const bySeq = new Map();
  for (const b of existing) {
    bySeq.set(b.sequenceNumber, b);
  }
  for (const b of incoming) {
    bySeq.set(b.sequenceNumber, b);
  }
  return Array.from(bySeq.values()).sort((a, b) => b.sequenceNumber - a.sequenceNumber);
}
