import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'https://restful-booker.herokuapp.com';

export const options = {
  stages: [
    { duration: '10s', target: 5 },
    { duration: '20s', target: 5 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<2000'],
  },
};

export default function () {
  const list = http.get(`${BASE_URL}/booking`, {
    headers: { Accept: 'application/json' },
  });
  check(list, {
    'list returns 200': (r) => r.status === 200,
  });

  const bookings = list.json();
  if (bookings.length > 0) {
    const id = bookings[Math.floor(Math.random() * bookings.length)].bookingid;
    const one = http.get(`${BASE_URL}/booking/${id}`, {
      headers: { Accept: 'application/json' },
    });
    check(one, {
      'single booking returns 200': (r) => r.status === 200,
    });
  }

  sleep(1);
}