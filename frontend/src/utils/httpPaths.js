export const account = {
    signUp: "/api/auth/signup",
    signIn: "/api/auth/signin",
}

export const session = {
    getAll: "/api/auth/sessions",
    refresh: "/api/auth/refresh",
    signout: "/api/auth/signout",
    signoutAll: "/api/auth/signout/sessions"
}

export const available = {
    rooms: "/api/inventory/availability",
}

export const addon = {}

export const bed = {}

export const booking = {
    customerBookings: page => `/api/booking/bookings/me?page=${page}`,
    singleCustomerBooking: id => `/api/booking/bookings/me/${id}`,
    bookingItem: (bookingID, itemID) => `/api/booking/bookings/me/${bookingID}/items/${itemID}`
}

export const cart = {}

export const registration = {}

export const image = {}

export const roomType = {}

export const roomTypeVariant = {}

export const room = {}

export const customer = {}

export const staff = {}