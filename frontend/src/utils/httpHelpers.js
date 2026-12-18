const errType = {
    401: "Unauthorized",
    403: "Forbidden",
    404: "Not found",
    405: "Method not allowed",
    408: "Time-out",
    409: "Conflict",
    429: "Too many requests",
    500: "Internal server error",
    503: "Service unavailable",
}


const formattedError = (httpRes, statusCode) => {
    if (statusCode == 400) {
        const response = httpRes.err.map(e => ({ field: e.field, message: e.error }));
        const type = "Validation";
        return { ok: false, type, errors: response }
    }

    return { ok: false, error: httpRes?.err, type: errType[statusCode] }
}

const httpMethod = {
    post: "POST",
    get: "GET",
    patch: "PATCH",
    put: "PUT",
    delete: "DELETE"
}

const handleApiResponse = async (req, response) => {
    const statusCode = req.status;
    if (!req.ok) {
        return formattedError(response, statusCode);
    }

    return { data: response, statusCode, ok: true };
}

/**
 * Formats accessToken to header auth-option, or null if missing
 * @param {String} accessToken the access-token to include in http request
 * @returns either null or header auth-option
 */
const formatAuthOption = accessToken => {
    if (!accessToken) return null;
    return { key: "Authorization", value: `Bearer ${accessToken}` };
}

/**
 * Formats request-body to request-option, or null if missing
 * @param {Object} data data to format into http options json body
 * @returns either null or request-body option
 */
const formatReqBody = (data) => {
    if (!data) return null;
    if (data instanceof FormData) return data;
    return JSON.stringify(data);
}

/**
 * @param {String} method Which http method to use; POST, GET, PATCH, PUT, or DELETE
 * @param {String} contentType content-type of request. Is optional, defaults to application/json
 * @param {String} accessToken access-token to include in request. Is optional
 * @param {Object} data json data to include in request. Is optional (not included with GET)
 */
const getReqOptions = ({ method, contentType, accessToken, data, credentials }) => {
    const defaultContentType = contentType || "application/json";
    const authOption = formatAuthOption(accessToken);
    const requestBody = formatReqBody(data);

    const headers = {}
    if (!(data instanceof FormData)) headers["Content-Type"] = defaultContentType;
    if (authOption) headers[authOption.key] = authOption.value;

    const options = {
        method,
        headers,
    }

    if (credentials) options.credentials = "include";

    if (requestBody && method != "GET") options.body = requestBody;
    return options;
}

export { getReqOptions, handleApiResponse, httpMethod }