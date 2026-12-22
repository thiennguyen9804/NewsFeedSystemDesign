import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: 10,
  duration: '30s',
  thresholds: {
    http_req_duration: ['p(95)<500'],
    http_req_failed: ['rate<0.01'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
  const token = `load-user-${__VU}`;
  const headers = {
    Authorization: `Bearer ${token}`,
    'Content-Type': 'application/json',
  };

  const postRes = http.post(
    `${BASE_URL}/v1/me/feed`,
    JSON.stringify({ content: `k6 post from vu ${__VU}`, media_urls: [] }),
    { headers }
  );
  check(postRes, { 'post 201 or 429': (r) => r.status === 201 || r.status === 429 });

  const feedRes = http.get(`${BASE_URL}/v1/me/feed?limit=20`, { headers });
  check(feedRes, { 'feed 200': (r) => r.status === 200 });

  sleep(1);
}
