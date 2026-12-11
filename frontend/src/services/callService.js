import { request } from "./apiRequest.js";
import * as httpPath from '../utils/httpPaths.js';

const account = {
    signIn: async (data) => {
        const path = httpPath.account.signIn;
        return await request.post({ path, data, credentials: true})
    },

    signup: async (data) => {
        const path = httpPath.account.signup;
        return await request.post({ path, data })
    }
}

const booking = {
    customerBookings: async (token, page) =>{
        const path = httpPath.booking.customerBookings(page);
        return await request.get({path, token})
    },
    singleCustomerBooking: async (token, id) =>{
        const path = httpPath.booking.singleCustomerBooking(id);
        return await request.get({path, token})
    },
    bookingItem: async(token, bookingID, itemID) =>{
        const path = httpPath.booking.bookingItem(bookingID, itemID);
        return await request.get({path, token})
    }
}

const api = {
    account,
    booking
}

export default api;
