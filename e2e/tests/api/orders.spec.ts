
import { test, expect } from '@playwright/test';

const STUDENT_ID = '202210337';

test('Create a valid order', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: {
      customerId: `C-${STUDENT_ID}`,
      quantity: 2,
      unitPrice: 30
    }
  });

  expect(response.status()).toBe(201);

  const order = await response.json();

  expect(order.id).toBeTruthy();
  expect(order.status).toBe('PAID');
  expect(order.total).toBe(60);
});

test('Empty customer ID is rejected', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: {
      customerId: '',
      quantity: 2,
      unitPrice: 30
    }
  });

  expect(response.status()).toBe(400);
});

test('Zero quantity is rejected', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: {
      customerId: `C-${STUDENT_ID}`,
      quantity: 0,
      unitPrice: 30
    }
  });

  expect(response.status()).toBe(400);
});

test('Created order can be read', async ({ request }) => {
  const createResponse = await request.post('/api/orders', {
    data: {
      customerId: `C-${STUDENT_ID}`,
      quantity: 2,
      unitPrice: 30
    }
  });

  expect(createResponse.status()).toBe(201);

  const order = await createResponse.json();

  const getResponse = await request.get(
    `/api/orders/${order.id}`
  );

  expect(getResponse.status()).toBe(200);

  const returnedOrder = await getResponse.json();

  expect(returnedOrder.id).toBe(order.id);
  expect(returnedOrder.total).toBe(60);
  expect(returnedOrder.status).toBe('PAID');
});

test('Unknown order returns 404', async ({ request }) => {
  const response = await request.get(
    '/api/orders/unknown-order-id'
  );

  expect(response.status()).toBe(404);
});
