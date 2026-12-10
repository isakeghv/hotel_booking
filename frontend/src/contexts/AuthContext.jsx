import {
  createContext,
  useCallback,
  useMemo,
  useState,
  useEffect,
  useContext,
} from "react";
import { session } from "../utils/httpPaths.js";

export const AuthContext = createContext(null);

function decodeJwt(token) {
  try {
    const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    const padded = base64.padEnd(
      base64.length + ((4 - (base64.length % 4)) % 4),
      "=",
    );
    return JSON.parse(atob(padded));
  } catch {
    return null;
  }
}

export const auth = {
  tokenIsExpired: () => true,
  refreshToken: async () => null,
};

export function AuthProvider({ children }) {
  const [accessToken, setAccessToken] = useState(null);
  const [isFetchingToken, setIsFetchingToken] = useState(true);

  const claims = useMemo(
    () => (accessToken ? decodeJwt(accessToken) : null),
    [accessToken],
  );

  const expiresAt = claims?.exp ? claims.exp * 1000 : null;
  const permissionLevel = claims?.permissionLevel ?? null;

  const isExpired = useCallback(() => {
    return expiresAt === null || Date.now() >= expiresAt;
  }, [expiresAt]);

  const refreshToken = useCallback(async () => {
    const response = await fetch(session.refresh, {
      method: "GET",
      credentials: "include",
      headers: {
        "Content-Type": "application/json",
      },
    });

    if (!response.ok) {
      setAccessToken(null);
      setIsFetchingToken(false);
      return null;
    }

    const { accessToken } = await response.json();
    setAccessToken(accessToken);
    setIsFetchingToken(false);

    return accessToken;
  }, []);

  const signOut = async () => {
    const response = await fetch(session.signout, {
      method: "POST",
      credentials: "include",
      headers: {
        Authorization: `Bearer ${accessToken}`,
        "Content-Type": "application/json",
      },
    });

    setAccessToken(null)
  };

  useEffect(() => {
    auth.tokenIsExpired = isExpired;
    auth.refreshToken = refreshToken;
  }, [isExpired]);

  useEffect(() => {
    setIsFetchingToken(true);
    refreshToken();
  }, []);

  const value = useMemo(
    () => ({
      accessToken,
      setAccessToken,
      refreshToken,
      permissionLevel,
      isExpired,
      signOut,
      isFetchingToken,
    }),
    [
      accessToken,
      setAccessToken,
      refreshToken,
      permissionLevel,
      isExpired,
      signOut,
      isFetchingToken,
    ],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
