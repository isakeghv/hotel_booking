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

const api = {
    account
}

export default api;
