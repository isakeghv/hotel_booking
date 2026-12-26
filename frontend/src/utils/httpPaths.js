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
    rooms: (guests, rooms, from, to) => `/api/inventory/availability?guests=${guests}&rooms=${rooms}&from=${from}&to=${to}`,
    variants: (id, rooms, from, to) => `/api/inventory/availability/roomtypes/${id}/variants?rooms=${rooms}&from=${from}&to=${to}`
}

export const addon = {
    getAddonExtras: `/api/inventory/extras`,
    getCategories: `/api/inventory/extras/categories`,
}

export const bed = {
    list: `/api/inventory/beds`
}

export const booking = {
    customerBookings: page => `/api/booking/bookings/me?page=${page}`,
    singleCustomerBooking: id => `/api/booking/bookings/me/${id}`,
    bookingItem: (bookingID, itemID) => `/api/booking/bookings/me/${bookingID}/items/${itemID}`,
    confirm: `/api/booking/confirm`,
    cancelBooking: (bookingID) => `/api/booking/bookings/me/${bookingID}/cancel`,
    cancelItem: (bookingID, itemID) =>`/api/booking/bookings/me/${bookingID}/items/${itemID}/cancel`,
    cancelExtra: (bookingID, itemID, extraID)=> `/api/booking/bookings/me/${bookingID}/items/${itemID}/extras/${extraID}/cancel`
}

export const cart = {
    getCart: `/api/booking/cart`,
    addRooms: `/api/booking/cart/rooms`,
    addExtra: (itemID, extraID) => `/api/booking/cart/rooms/${itemID}/extras/${extraID}`,
    singleItem: itemID => `/api/booking/cart/rooms/${itemID}`,
    addExtraInSearch: (selectionID, extraID) => `/api/booking/cart/selections/${selectionID}/extras/${extraID}`

}

export const registration = {}

export const image = {
    upload: roomTypeID => `/api/inventory/roomtypes/${roomTypeID}/images`,
    setPrimary: (roomTypeID, imageID) => `/api/inventory/roomtypes/${roomTypeID}/images/${imageID}/primary`
}

export const roomType = {
    guestList: `/api/inventory/roomtypes`,
    staffList: `/api/inventory/staff/roomtypes`,
    singleRoomType: id => `/api/inventory/roomtypes/${id}`,
    addBed: (roomTypeID, bedID) => `/api/inventory/roomtypes/${roomTypeID}/beds/${bedID}`,
    addExtra: (roomTypeID, extraID, amount, showAmount) => `/api/inventory/roomtypes/${roomTypeID}/extras/${extraID}?amount=${amount}&showAmount=${showAmount}`,
}

export const roomTypeVariant = {
    list: roomTypeID => `/api/inventory/roomtypes/${roomTypeID}/variants`,
    single: (roomTypeID, variantID) => `/api/inventory/roomtypes/${roomTypeID}/variants/${variantID}`
}

export const room = {}

export const customer = {}

export const staff = {
    getNewRoomTypeExtras: (roomTypeID) => `/api/inventory/roomtypes/${roomTypeID}/extras/addable`,
    getNewVariantExtras: (variantID) => `/api/inventory/variants/${variantID}/extras/addable`,
    createNewVariant: (roomTypeID) => `/api/inventory/roomtypes/${roomTypeID}/variants`,
    addExtraToVariant: (variantID, extraID) => `/api/inventory/variants/${variantID}/extras/${extraID}`,
    getUserList: (page = 1) => `/api/users?page=${page}`,
    getUsersByQuery: (query) => `/api/users/search?${query}`,
    getUserBookings: (userID, page = 1) => `/api/booking/users/${userID}/bookings?page=${page}`,
    getUserSingleBooking: (bookingID, userID) => `/api/booking/users/${userID}/bookings/${bookingID}`,
    cancelSingleUsersBooking: (bookingID, userID, ingoreRefundDeadline = false) => `/api/booking/users/${userID}/bookings/${bookingID}/cancel?ignoreRefundDeadline=${ingoreRefundDeadline}`
}