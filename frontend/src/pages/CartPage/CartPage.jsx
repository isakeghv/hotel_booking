import { useState } from "react";
import styles from "./CartPage.module.css";
import { useCart } from "../../contexts/CartContext";
import { Link, useNavigate } from "react-router";
import Button from "../../components/Button/Button";
import { useAuth } from "../../contexts/AuthContext";
import api from "../../services/callService";
import PopUpWindow from "../../components/PopUpWindow/PopUpWindow";
import LoadingPage from "../LoadingPage/LoadingPage";

export default function CartPage() {
  const [isLoading, setIsLoading] = useState(false);
  const { accessToken } = useAuth();
  const [error, setError] = useState(null);
  const { shoppingCart, setShoppingCart, getCart, isFetchingCart } = useCart();
  const navigate = useNavigate();
  const [confirmTarget, setConfirmTarget] = useState(null);

  const handleRemoveItem = async (itemId) => {
    setIsLoading(true);
    // TODO: Add logic to remove an item from a cart
    const res = await api.cart.removeItem(accessToken, itemId);

    console.log(res);

    await getCart();
    setIsLoading(false);
  };

  const handleDeleteCart = async () => {
    setIsLoading(true);
    const res = await api.cart.deleteCart(accessToken);
    await getCart();
    setIsLoading(false);
    // Todo : Add logic to cancel cart
  };

  const currency = shoppingCart?.currency;
  const items = shoppingCart?.items?.filter((item) => !item.cancelled) ?? [];

  const formatStay = (from, nights) => {
    const start = new Date(from);
    const end = new Date(from);
    end.setDate(end.getDate() + nights);

    const options = { weekday: "short", day: "numeric", month: "short" };
    return `${start.toLocaleDateString(undefined, options)} – ${end.toLocaleDateString(undefined, options)}`;
  };

  const formatExpiry = (date) => {
    return new Date(date).toLocaleString(undefined, {
      weekday: "short",
      day: "numeric",
      month: "short",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const handleConfirm = async () => {
    if (confirmTarget?.type === "cart") await handleDeleteCart();
    if (confirmTarget?.type === "item")
      await handleRemoveItem(confirmTarget.item.itemId);
    setConfirmTarget(null);
  };

  if (isFetchingCart || isLoading) {
    return <LoadingPage text="Fetching updated shopping-cart" />;
  }

  if (!shoppingCart || items.length === 0) {
    return (
      <section className={styles.empty} aria-labelledby="cart-title">
        <h1 id="cart-title" className={styles.empty__title}>
          Your cart is empty
        </h1>
        <p className={styles.empty__text}>
          Rooms you add while searching are kept here until you check out.
        </p>
        <Link to="/" className={styles.empty__link}>
          Search for rooms
        </Link>
      </section>
    );
  }

  return (
    <article className={styles.checkout} aria-labelledby="cart-title">
      <header className={styles.checkout__header}>
        <h1 id="cart-title" className={styles.checkout__title}>
          Your cart
        </h1>
        {shoppingCart.expiresAt && (
          <p className={styles.checkout__expiry}>
            Rooms are held until{" "}
            <time dateTime={shoppingCart.expiresAt}>
              {formatExpiry(shoppingCart.expiresAt)}
            </time>
          </p>
        )}
      </header>

      <div className={styles.checkout__layout}>
        <section className={styles.rooms} aria-labelledby="rooms-title">
          <div className={styles.rooms__header}>
            <h2 id="rooms-title" className={styles.rooms__title}>
              Rooms{" "}
              <span className={styles.rooms__count}>({items.length})</span>
            </h2>
            <Button
              danger
              isLinkStyle
              type="button"
              text="Delete cart"
              aria="Delete cart"
              onClick={() => setConfirmTarget({ type: "cart" })}
            />
          </div>

          <ul className={styles.rooms__list}>
            {items.map((item) => {
              const extras =
                item.extras?.filter((extra) => !extra.cancelled) ?? [];

              return (
                <li key={item.itemId} className={styles.room}>
                  {item.image?.filePath && (
                    <img
                      src={item.image.filePath}
                      alt={item.image.altText ?? ""}
                      className={styles.room__img}
                    />
                  )}

                  <div className={styles.room__content}>
                    <div className={styles.room__heading}>
                      <h3 className={styles.room__title}>{item.roomType}</h3>
                      {item.variant && (
                        <p className={styles.room__variant}>{item.variant}</p>
                      )}
                    </div>

                    <p className={styles.room__stay}>
                      {formatStay(item.from, item.nights)} · {item.nights}{" "}
                      {item.nights === 1 ? "night" : "nights"}
                    </p>

                    <dl className={styles.prices}>
                      <div className={styles.prices__row}>
                        <dt>
                          Room, {item.nights}{" "}
                          {item.nights === 1 ? "night" : "nights"}
                        </dt>
                        <dd>
                          {item.price} {currency}
                        </dd>
                      </div>
                      {extras.map((extra) => {
                        return (
                          <div
                            key={extra.extraId}
                            className={styles.prices__row}
                          >
                            <dt>
                              {extra.name}
                              {extra.amount > 1 && ` × ${extra.amount}`}
                            </dt>
                            <dd>
                              {extra.price} {currency}
                            </dd>
                          </div>
                        );
                      })}
                    </dl>

                    <div className={styles.room__actions}>
                      <Button
                        danger
                        isLinkStyle
                        type="button"
                        text="Remove room"
                        aria={`Remove ${item.roomType} from cart`}
                        onClick={() => setConfirmTarget({ type: "item", item })}
                      />
                    </div>
                  </div>
                </li>
              );
            })}
          </ul>
        </section>

        <aside className={styles.summary} aria-labelledby="summary-title">
          <h2 id="summary-title" className={styles.summary__title}>
            Summary
          </h2>
          <dl className={styles.summary__list}>
            <div className={styles.summary__row}>
              <dt>Rooms</dt>
              <dd>{items.length}</dd>
            </div>
            <div
              className={`${styles.summary__row} ${styles["summary__row--total"]}`}
            >
              <dt>Total</dt>
              <dd aria-live="polite">
                {shoppingCart.total} {currency}
              </dd>
            </div>
          </dl>
          <footer className={styles.summary__footer}>
            <Button
              type="button"
              onClick={() => navigate("/checkout/addons")}
              text="Continue to checkout"
            />
          </footer>
        </aside>
      </div>

      {confirmTarget && (
        <PopUpWindow
          onExit={() => setConfirmTarget(null)}
          labelledBy="confirm-title"
          describedBy="confirm-text"
        >
          <h2 id="confirm-title" className={styles.confirm__title}>
            {confirmTarget.type === "cart"
              ? "Delete cart?"
              : `Remove ${confirmTarget.item.roomType}?`}
          </h2>
          <p id="confirm-text" className={styles.confirm__text}>
            {confirmTarget.type === "cart"
              ? "All rooms in your cart will be removed and no longer held for you."
              : `This room (${formatStay(confirmTarget.item.from, confirmTarget.item.nights)}) and its extras will be removed from your cart and no longer held for you.`}
          </p>
          <div className={styles.confirm__actions}>
            <Button
              type="button"
              text="Keep"
              aria="Keep and close"
              onClick={() => setConfirmTarget(null)}
            />
            <Button
              danger
              type="button"
              text={
                confirmTarget.type === "cart" ? "Delete cart" : "Remove room"
              }
              aria={
                confirmTarget.type === "cart"
                  ? "Confirm deleting the cart"
                  : "Confirm removing the room"
              }
              onClick={handleConfirm}
            />
          </div>
        </PopUpWindow>
      )}
    </article>
  );
}
