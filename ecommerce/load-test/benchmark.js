import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Counter, Rate } from 'k6/metrics';

const getOrderDuration   = new Trend('get_order_duration',   true);
const postOrderDuration  = new Trend('post_order_duration',  true);
const getProductDuration = new Trend('get_product_duration', true);
const errorRate          = new Rate('error_rate');

// Track which instance served each request — proves round-robin distribution
const orderInstance1  = new Counter('order_served_by_1');
const orderInstance2  = new Counter('order_served_by_2');
const orderInstance3  = new Counter('order_served_by_3');

export const options = {
    stages: [
        { duration: '30s', target: 50   },
        { duration: '30s', target: 100  },
        { duration: '30s', target: 200  },
        { duration: '30s', target: 300  },
        { duration: '30s', target: 0    },
    ],
    thresholds: {
        'get_order_duration':   ['p(95)<200'],
        'post_order_duration':  ['p(95)<500'],
        'get_product_duration': ['p(95)<200'],
        'error_rate':           ['rate<0.01'],
    },
};

const ORDER_BASE   = 'http://localhost:8081';
const PRODUCT_BASE = 'http://localhost:8082';

export default function () {
    const productId = Math.floor(Math.random() * 100000) + 1;
    const page      = Math.floor(Math.random() * 1000);

    // GET product via Nginx → product cluster
    const r1 = http.get(`${PRODUCT_BASE}/products/${productId}`, {
        tags: { name: 'get_product' },
    });
    check(r1, { 'get product 200': (r) => r.status === 200 });
    errorRate.add(r1.status !== 200);
    getProductDuration.add(r1.timings.duration);

    // GET orders via Nginx → order cluster
    const r2 = http.get(`${ORDER_BASE}/orders?page=${page}&size=20`, {
        tags: { name: 'get_orders' },
    });
    check(r2, { 'get order 200': (r) => r.status === 200 });
    errorRate.add(r2.status !== 200);
    getOrderDuration.add(r2.timings.duration);

    // Track which order instance served this request
    if (r2.status === 200) {
        const body = JSON.parse(r2.body);
        if (body.servedBy === 'order-1') orderInstance1.add(1);
        if (body.servedBy === 'order-2') orderInstance2.add(1);
        if (body.servedBy === 'order-3') orderInstance3.add(1);
    }

    // POST order via Nginx → order cluster
    const r3 = http.post(
        `${ORDER_BASE}/orders?productId=${productId}&quantity=${Math.floor(Math.random() * 5) + 1}`,
        null,
        { tags: { name: 'post_order' } }
    );
    check(r3, { 'post order 200': (r) => r.status === 200 });
    errorRate.add(r3.status !== 200);
    postOrderDuration.add(r3.timings.duration);

    sleep(0.5);
}
