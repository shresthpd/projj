import { apiClient } from './client';

export const TerminalAPI = {
  getTerminals: () => apiClient.get('/terminals').then((res) => res.data),
  getProducts: () => apiClient.get('/terminals/products').then((res) => res.data),
  createOrder: (terminalId: number, data: any) =>
    apiClient.post(`/terminals/${terminalId}/orders`, data).then((res) => res.data),
  proceedToPayment: (terminalId: number, orderId: number) =>
    apiClient.post(`/terminals/${terminalId}/orders/${orderId}/proceed-to-payment`).then((res) => res.data),
  getTerminalOrders: (terminalId: number, status?: string) =>
    apiClient.get(`/terminals/${terminalId}/orders`, { params: { status } }).then((res) => res.data),
};

export const ServiceOrderAPI = {
  getOrders: (status: string = 'PENDING_PAYMENT') =>
    apiClient.get('/service/orders', { params: { status } }).then((res) => res.data),
  getOrderById: (orderId: number) => apiClient.get(`/service/orders/${orderId}`).then((res) => res.data),
};

export const NotificationAPI = {
  getNotifications: () => apiClient.get('/notifications').then((res) => res.data),
  sendSmsDemo: (data: { phoneNumber: string; message: string }) =>
    apiClient.post('/notifications/send-sms-demo', data).then((res) => res.data),
};

export const PaymentAPI = {
  initiateStripe: (data: { orderId: number }) =>
    apiClient.post('/payments/card/stripe/initiate', data).then((res) => res.data),
  confirmRazorpay: (data: any) =>
    apiClient.post('/payments/razorpay/confirm', data).then((res) => res.data),
};