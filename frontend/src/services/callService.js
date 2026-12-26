import { request } from "./apiRequest.js";
import * as httpPath from '../utils/httpPaths.js';

const account = {
    signIn: async (data) => {
        const path = httpPath.account.signIn;
        return await request.post({ path, data, credentials: true })
    },

    signup: async (data) => {
        const path = httpPath.account.signup;
        return await request.post({ path, data })
    }
}

const booking = {
    customerBookings: async (token, page) => {
        const path = httpPath.booking.customerBookings(page);
        return await request.get({ path, token })
    },
    singleCustomerBooking: async (token, id) => {
        const path = httpPath.booking.singleCustomerBooking(id);
        return await request.get({ path, token })
    },
    bookingItem: async (token, bookingID, itemID) => {
        const path = httpPath.booking.bookingItem(bookingID, itemID);
        return await request.get({ path, token })
    },
    confirm: async (token, data) => {
        const path = httpPath.booking.confirm;
        return await request.post({ path, token, data })
    },
    cancelBooking: async (token, bookingID) => {
        const path = httpPath.booking.cancelBooking(bookingID);
        return await request.post({ path, token });
    },
    cancelItem: async (token, bookingID, itemID) => {
        const path = httpPath.booking.cancelItem(bookingID, itemID);
        return await request.post({ path, token });
    },
    cancelExtra: async (token, bookingID, itemID, extraID) => {
        const path = httpPath.booking.cancelExtra(bookingID, itemID, extraID);
        return await request.post({ path, token });
    }
}

const cart = {
    getCart: async (token) => {
        const path = httpPath.cart.getCart;
        return await request.get({ token, path });
    },
    addRoom: async (data, token) => {
        const path = httpPath.cart.addRooms;
        return await request.post({ token, data, path })
    },
    deleteCart: async (token) => {
        const path = httpPath.cart.getCart;
        return await request.delete({ token, path });
    },
    deleteExtra: async (token, itemID, extraID) => {
        const path = httpPath.cart.addExtra(itemID, extraID);
        return await request.delete({ token, path });
    },
    addExtra: async (token, itemID, extraID, data) => {
        const path = httpPath.cart.addExtra(itemID, extraID);
        return await request.patch({ token, path, data });
    },
    removeItem: async (token, itemID) => {
        const path = httpPath.cart.singleItem(itemID);
        return await request.delete({ token, path });
    },
    addExtraInSearch: async (token, selectionID, extraID) => {
        const path = httpPath.cart.addExtraInSearch(selectionID, extraID);
        return await request.put({ token, path });
    }
}

const inventory = {
    customerSearchAvailability: async (guests, rooms, from, to) => {
        const path = httpPath.available.rooms(guests, rooms, from, to)
        return await request.get({ path });
    },
    customerSearchVariants: async (id, rooms, from, to) => {
        const path = httpPath.available.variants(id, rooms, from, to)
        return await request.get({ path });
    },
    singleRoomType: async (id) => {
        const path = httpPath.roomType.singleRoomType(id);
        return await request.get({ path });
    },
    getAddonExtras: async (token) => {
        const path = httpPath.addon.getAddonExtras;
        return await request.get({ path, token });
    },
    roomTypes: async (token, permission) => {
        const isStaff = token && permission >= 1;
        const path = httpPath.roomType[isStaff ? "staffList" : "guestList"];
        const content = isStaff ? {path, token} : {path};
        return await request.get(content);

    },
    getBeds: async (token) => {
        const path = httpPath.bed.list;
        return await request.get({ path, token });
    },
    addBedToRoomType: async (token, roomTypeID, bedID, amount) => {
        const path = httpPath.roomType.addBed(roomTypeID, bedID);
        return await request.post({ path, token, data: { amount } });
    },
    addExtraToRoomType: async (token, roomTypeID, extraID, amount, showAmount) => {
        const path = httpPath.roomType.addExtra(roomTypeID, extraID, amount, showAmount);
        return await request.post({ path, token });
    },
    uploadRoomTypeImage: async (token, roomTypeID, data) => {
        const path = httpPath.image.upload(roomTypeID);
        return await request.post({ path, token, data });
    },
    setPrimaryImage: async (token, roomTypeID, imageID) => {
        const path = httpPath.image.setPrimary(roomTypeID, imageID);
        return await request.put({ path, token });
    },
    roomTypeVariants: async (token, roomTypeID) => {
        const path = httpPath.roomTypeVariant.list(roomTypeID);
        return await request.get({ path, token });
    },
    getNewRoomTypeExtras: async(token, roomTypeID) =>{
        const path = httpPath.staff.getNewRoomTypeExtras(roomTypeID);
        return await request.get({token, path});
    },
    getNewVariantExtras: async(token, variantID) =>{
        const path = httpPath.staff.getNewVariantExtras(variantID);
        return await request.get({token, path});
    },
    createNewVariant: async(token, roomTypeID, data) =>{
        const path = httpPath.staff.createNewVariant(roomTypeID);
        return await request.post({token, path, data});
    },
    addExtraToVariant: async(token, variantID, extraID, data) =>{
        const path = httpPath.staff.addExtraToVariant(variantID, extraID);
        return await request.post({token, data, path});
    },
    singleVariant: async(token, roomTypeID, variantID) =>{
        const path = httpPath.roomTypeVariant.single(roomTypeID, variantID);
        return await request.get({token, path});
    },
    getExtraCategories: async(token) =>{
        const path = httpPath.addon.getCategories;
        return await request.get({token, path});
    },
    createExtra: async(token, data) =>{
        const path = httpPath.addon.getAddonExtras;
        return await request.post({token, path, data});
    },
    createExtraCategory: async(token, data) =>{
        const path = httpPath.addon.getCategories;
        return await request.post({token, path, data})
    }
}

const staff = {
    getUserList: async(token, page) =>{
        const path = httpPath.staff.getUserList(page);
        return await request.get({token, path});
    },
    getUsersByQuery: async(token, query) => {
        const path = httpPath.staff.getUsersByQuery(query);
        return await request.get({token, path});
    },
    getUserBookings: async(token, userID, page) =>{
        const path = httpPath.staff.getUserBookings(userID, page);
        return await request.get({token, path});
    },
    getUserSingleBooking: async(token, bookingID, userID) =>{
        const path = httpPath.staff.getUserSingleBooking(bookingID, userID);
        return await request.get({path, token});
    },
    cancelSingleUsersBooking: async(token, bookingID, userID, ignoreRefundDeadline) =>{
        const path = httpPath.staff.cancelSingleUsersBooking(bookingID, userID, ignoreRefundDeadline);
        return await request.post({path, token});
    }
}

const api = {
    account,
    booking,
    inventory,
    cart,
    staff
}

export default api;
