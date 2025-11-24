import http from './http'

export function createFlightOrder(flightId: number) {
  return http.post('/order/create', { type: 'FLIGHT', flightId })
}

export function createHotelOrder(roomId: number, nights: number) {
  return http.post('/order/create', { type: 'HOTEL', roomId, nights })
}

export function createScenicOrder(ticketId: number, quantity: number) {
  return http.post('/order/create', { type: 'SCENIC', ticketId, quantity })
}

export function createCarOrder(carId: number, days: number) {
  return http.post('/order/create', { type: 'CAR', carId, days })
}

export function createRestaurantOrder(restaurantId: number, people: number) {
  return http.post('/order/create', { type: 'RESTAURANT', restaurantId, people })
}

export function payOrder(id: number) {
  return http.post(`/order/${id}/pay`)
}

export function listOrders(params: { type?: string; status?: string }) {
  return http.get('/order/list', { params })
}
