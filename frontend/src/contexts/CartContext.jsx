import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";
import { useAuth } from "./AuthContext";
import api from "../services/callService";

export const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { accessToken, permissionLevel, isFetchingToken } = useAuth();
  const [shoppingCart, setShoppingCart] = useState(null);

  const getCart = useCallback(async () => {
    if (isFetchingToken || !accessToken || permissionLevel !== 0) return;

    const res = await api.cart.getCart(accessToken);

    if (!res.ok) {
        setShoppingCart(null);
        return;
    };

    setShoppingCart(res.data?.cart);
    return res.data;
  }, [accessToken, permissionLevel, isFetchingToken]);

  useEffect(() => {
    getCart();
  }, [getCart]);

  const value = useMemo(
    () => ({
      shoppingCart,
      setShoppingCart,
      getCart,
    }),
    [shoppingCart, getCart],
  );

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export const useCart = () => useContext(CartContext);
