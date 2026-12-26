import ws from 'k6/ws';
import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const deliveriesReceived = new Counter('deliveries_received');
const missedDeliveries = new Counter('missed_deliveries');
const deliveryLatencyMs = new Trend('delivery_latency_ms');

export const options = {
  vus: 50,
  duration: '30s',
};

const API_BASE = __ENV.API_BASE_URL || 'http://localhost:8080';
const WS_URL = __ENV.WS_URL || 'ws://localhost:8080/ws';
const EMAIL = __ENV.DEMO_USER_EMAIL || 'user@krikbuzz.live';
const PASSWORD = __ENV.DEMO_USER_PASSWORD || 'UserPass123!';

export function setup() {
  const res = http.post(
    `${API_BASE}/api/auth/login`,
    JSON.stringify({ email: EMAIL, password: PASSWORD }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  check(res, { 'login status 200': (r) => r.status === 200 });
  return { token: res.json('token') };
}

export default function (data) {
  let lastSeq = 0;

  ws.connect(WS_URL, {}, function (socket) {
    socket.on('open', () => {
      const connectFrame =
        `CONNECT\naccept-version:1.2\nAuthorization:Bearer ${data.token}\n\n\0`;
      socket.send(connectFrame);
    });

    socket.on('message', (raw) => {
      if (raw.startsWith('CONNECTED')) {
        socket.send('SUBSCRIBE\nid:sub-0\ndestination:/topic/match/demo\n\n\0');
        return;
      }

      if (raw.startsWith('MESSAGE')) {
        const bodyStart = raw.indexOf('\n\n');
        if (bodyStart === -1) return;
        const jsonText = raw.substring(bodyStart + 2).replace(/\0/g, '');
        const event = JSON.parse(jsonText);

        if (event.type === 'BALL_DELIVERED') {
          const seq = event.sequenceNumber;
          if (lastSeq > 0 && seq > lastSeq + 1) {
            missedDeliveries.add(seq - lastSeq - 1);
          }
          lastSeq = Math.max(lastSeq, seq);
          deliveriesReceived.add(1);

          if (event.ball && event.ball.createdAt) {
            const latency = Date.now() - Date.parse(event.ball.createdAt);
            if (latency >= 0) deliveryLatencyMs.add(latency);
          }
        }
      }
    });

    socket.setTimeout(() => {
      socket.close();
    }, 25000);
  });

  sleep(1);
}
