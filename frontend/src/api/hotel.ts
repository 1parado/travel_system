import http from './http'

export function listHotels(params: { city: string; page?: number; size?: number }) {
  return http.get('/hotel', { params })
}

export function getHotel(id: number) {
  return http.get(`/hotel/${id}`)
}

export function getHotelRooms(id: number) {
  return http.get(`/hotel/${id}/rooms`)
}

