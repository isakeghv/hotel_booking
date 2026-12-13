import { Outlet } from "react-router";
import Header from "../components/Header/Header";
import styles from "./Layout.module.css";
import { useAuth } from "../contexts/AuthContext";
import { useCart } from "../contexts/CartContext";
import Cart from "../components/Cart/Cart";
import { useNavigate } from "react-router";

export default function Layout({ children }) {
  const { accessToken, permissionLevel } = useAuth();
  const { shoppingCart } = useCart();
  const navigate = useNavigate();

  return (
    <>
      <Header>
        {shoppingCart && (
          <Cart data={shoppingCart} onNavigate={(page) => navigate(page)} />
        )}
      </Header>
      <main className={styles.main}>
        <Outlet />
      </main>
    </>
  );
}
