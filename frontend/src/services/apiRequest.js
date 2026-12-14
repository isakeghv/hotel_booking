import { getReqOptions, handleApiResponse, httpMethod, } from "../utils/httpHelpers.js";
import { auth } from "../contexts/AuthContext.jsx";

const getApiResponse = async (path, options) => {
    const request = await fetch(path, options);
    if (request.status == 204){
        return handleApiResponse(request, {})
    }
    const response = await request.json();
    return handleApiResponse(request, response)
}

const checkAccessToken = async token => {
    if (token && auth.tokenIsExpired()) return await auth.refreshToken();
    return token;
}

export const request = {
    post: async ({ path, data, token, credentials = false }) => {
        let accessToken = await checkAccessToken(token);

        const method = httpMethod.post;
        const options = getReqOptions({ method, accessToken, data, credentials })

        return await getApiResponse(path, options);
    },

    get: async ({ path, token, credentials = false }) => {
        let accessToken = await checkAccessToken(token);

        const method = httpMethod.get;
        const options = getReqOptions({ method, accessToken, credentials })

        return await getApiResponse(path, options);
    },

    patch: async ({ path, data, token, credentials = false }) => {
        let accessToken = await checkAccessToken(token);

        const method = httpMethod.patch;
        const options = getReqOptions({ method, accessToken, data, credentials })

        return await getApiResponse(path, options);
    },

    put: async ({ path, data, token, credentials = false }) => {
        let accessToken = await checkAccessToken(token);

        const method = httpMethod.put;
        const options = getReqOptions({ method, accessToken, data, credentials })

        return await getApiResponse(path, options);
    },

    delete: async ({ path, data, token, credentials = false }) => {
        let accessToken = await checkAccessToken(token);

        const method = httpMethod.delete;
        const options = getReqOptions({ method, accessToken, data, credentials })

        return await getApiResponse(path, options);
    },
}