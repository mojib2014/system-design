import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Counter, Rate } from 'k6/metrics';

const getOrderDuration    = new Trend('get_order_duration',    true);
const postOrderDuration   = new Trend('post_order_duration',   true);
const getProductDuration  = new Trend('get_product_duration',  true);
const errorRate           = new Rate('error_rate');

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

const BASE_ORDER   = 'http://localhost:8081';
const BASE_PRODUCT = 'http://localhost:8082';

export default function () {
    const productId = Math.floor(Math.random() * 100000) + 1;

    // GET product
    const r1 = http.get(`${BASE_PRODUCT}/products/${productId}`, {
        tags: { name: 'get_product' },
    });
    check(r1, { 'get product 200': (r) => r.status === 200 });
    errorRate.add(r1.status !== 200);
    getProductDuration.add(r1.timings.duration);

    // GET order — use page-based list instead of random ID to avoid 404s
    const page = Math.floor(Math.random() * 1000);
    const r2 = http.get(`${BASE_ORDER}/orders?page=${page}&size=20`, {
        tags: { name: 'get_orders' },
    });
    check(r2, { 'get order 200': (r) => r.status === 200 });
    errorRate.add(r2.status !== 200);
    getOrderDuration.add(r2.timings.duration);

    // POST order
    const r3 = http.post(
        `${BASE_ORDER}/orders?productId=${productId}&quantity=${Math.floor(Math.random() * 5) + 1}`,
        null,
        { tags: { name: 'post_order' } }
    );
    check(r3, { 'post order 200': (r) => r.status === 200 });
    errorRate.add(r3.status !== 200);
    postOrderDuration.add(r3.timings.duration);

    sleep(0.5);
}
