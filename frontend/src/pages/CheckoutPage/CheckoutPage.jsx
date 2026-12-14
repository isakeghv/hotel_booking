import { useEffect, useState } from "react";
import { useCart } from "../../contexts/CartContext";
import styles from "./CheckoutPage.module.css";
import api from "../../services/callService";
import { useAuth } from "../../contexts/AuthContext";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import Button from "../../components/Button/Button";

export default function CheckoutPage() {
  const { accessToken } = useAuth();
  const [isLoading, setIsLoading] = useState(false);
  const [extras, setExtras] = useState([]);
  const { shoppingCart, setShoppingCart, getCart } = useCart();
  const [error, setError] = useState(null);

  const getExtras = async () => {
    const res = await api.inventory.getAddonExtras(accessToken);

    setIsLoading(false);

    if (!res.ok) {
      setError(res);
      return;
    }

    const extras = res?.data?.extras.filter((e) => e.addonPossible);
    console.log(extras);
    setExtras(extras);
  };

    // Handles both adding, and changing amount (new amount-number will be used)
    const handleAddExtra = async(extraId, itemId, amount) =>{
        // TODO : logic for adding (or changing amount of) an extra on an item
        const res = await api.cart.addExtra(accessToken, itemId, extraId, {amount})
        console.log(res)
        await getCart()
    }

    const handleRemoveExtra = async(extraId, itemId) =>{
        // TODO : Add logic to
        const res = await api.cart.deleteExtra(accessToken, itemId, extraId);
        console.log(res)
        await getCart()
    }

  useEffect(() => {
    setError(null);
    setIsLoading(true);
    getExtras();
  }, []);

  if (isLoading) {
    return <LoadingPage text="Loading content" />;
  }

  if (error) {
    return <ErrorPage errorResponse={res} />;
  }

  return (
    <div className={styles.container}>
      <section className={styles.extras}>
        {extras.map((extra, i) => (
          <p key={i} className={styles.extra__paragraph}>
            {JSON.stringify(extra)}
            <br />
          </p>
        ))}
      </section>
      <aside className={styles.cart}></aside>
      <footer className={styles.container__footer}>
        <Button danger text="Previous page" />
        <Button danger text="Go to payment" />
      </footer>
    </div>
  );
}
