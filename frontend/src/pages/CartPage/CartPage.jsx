import { useEffect, useState } from "react";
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
  const [now, setNow] = useState(() => Date.now());
  const [addTargetId, setAddTargetId] = useState(null);
  const [availableExtras, setAvailableExtras] = useState(null);
  const [isLoadingExtras, setIsLoadingExtras] = useState(false);
  const [extrasErr, setExtrasErr] = useState(null);

  const expiresAt = shoppingCart?.expiresAt;

  useEffect(() => {
    if (!expiresAt) return;
    const interval = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(interval);
  }, [expiresAt]);

  const handleRemoveItem = async (itemId) => {
    setIsLoading(true);
    // TODO: Add logic to remove an item from a cart
    const res = await api.cart.removeItem(accessToken, itemId);

    await getCart();
    setIsLoading(false);
  };

  const handleDeleteCart = async () => {
    setIsLoading(true);
    const res = await api.cart.deleteCart(accessToken);
    await getCart();
    setIsLoading(false);
  };

  const handleDeleteExtra = async(extraID, itemID) =>{
    setIsLoading(true);
    const res = await api.cart.deleteExtra(accessToken, itemID, extraID);
    await getCart();
    setIsLoading(false);
  }

  // used to fetch the extras to display in menu
  const handleGetExtras = async() =>{
    // Should initiate a loading-component in menu for displaying extras.
    if (availableExtras) return;

    setIsLoadingExtras(true);
    setExtrasErr(null);
    const res = await api.inventory.getAddonExtras(accessToken);
    setIsLoadingExtras(false);

    if (!res.ok) {
      setExtrasErr("The extras could not be loaded. Please try again.");
      return;
    }

    setAvailableExtras(res.data?.extras ?? []);
  }

  const handleOpenAddMenu = (itemId) => {
    setAddTargetId(itemId);
    handleGetExtras();
  };

  const handleAddExtra = async(extraID, itemID, guests) =>{
    setIsLoading(true);
    const res = await api.cart.addExtra(accessToken, itemID, extraID, {amount: guests})
    await getCart();
    setIsLoading(false);
  }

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
    return new Date(date).toLocaleTimeString(undefined, {
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const secondsLeft = expiresAt
    ? Math.max(Math.floor((new Date(expiresAt).getTime() - now) / 1000), 0)
    : 0;
  const hasExpired = Boolean(expiresAt) && secondsLeft === 0;

  const formatTimeLeft = (seconds) => {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;
    const pad = (value) => String(value).padStart(2, "0");

    if (hours > 0) return `${hours}:${pad(minutes)}:${pad(secs)}`;
    return `${pad(minutes)}:${pad(secs)}`;
  };

  const addTarget = items.find((item) => item.itemId === addTargetId);

  const addableCategories = addTarget
    ? (availableExtras ?? [])
        .map((category) => ({
          ...category,
          extras:
            category.extras?.filter(
              (extra) =>
                !addTarget.includes?.some(
                  (included) => included.extraId === extra.extraId,
                ) &&
                !addTarget.extras?.some(
                  (added) => added.extraId === extra.extraId,
                ),
            ) ?? [],
        }))
        .filter((category) => category.extras.length > 0)
    : [];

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
        {expiresAt && (
          <div
            className={`${styles.timer} ${hasExpired ? styles["timer--expired"] : ""}`}
          >
            <svg
              className={styles.timer__icon}
              viewBox="0 0 24 24"
              aria-hidden="true"
              focusable="false"
            >
              <circle cx="12" cy="13" r="8" />
              <path d="M12 9v4l2.5 2.5M9.5 3h5" />
            </svg>
            {hasExpired ? (
              <p className={styles.timer__text} role="alert">
                Your rooms are no longer held. Add them again to book.
              </p>
            ) : (
              <div className={styles.timer__content}>
                <p className={styles.timer__label}>Your rooms are held for</p>
                <p className={styles.timer__value} role="timer">
                  {formatTimeLeft(secondsLeft)}
                </p>
                <p className={styles.timer__text}>
                  Until{" "}
                  <time dateTime={expiresAt}>{formatExpiry(expiresAt)}</time>
                </p>
              </div>
            )}
          </div>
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

                    {item.includes?.length > 0 && (
                      <div className={styles.includes}>
                        <h4 className={styles.includes__title}>Included</h4>
                        <ul className={styles.includes__list}>
                          {item.includes.map((included) => {
                            return (
                              <li
                                key={included.extraId}
                                className={styles.includes__item}
                              >
                                {included.name}
                                {included.amount > 1 &&
                                  ` × ${included.amount}`}
                              </li>
                            );
                          })}
                        </ul>
                      </div>
                    )}

                    <dl className={styles.prices}>
                      <div className={styles.prices__row}>
                        <dt>
                          Room, {item.nights}{" "}
                          {item.nights === 1 ? "night" : "nights"}
                        </dt>
                        <dd>
                          {item.total} {currency}
                        </dd>
                      </div>
                    </dl>

                    <div className={styles.extras}>
                      <div className={styles.extras__header}>
                        <h4 className={styles.extras__title}>Extras</h4>
                        <Button
                          isLinkStyle
                          type="button"
                          text="Add extras"
                          aria={`Add extras to ${item.roomType}`}
                          onClick={() => handleOpenAddMenu(item.itemId)}
                        />
                      </div>

                      {extras.length === 0 && (
                        <p className={styles.extras__empty}>
                          No extras added
                        </p>
                      )}

                      {extras.length > 0 && (
                        <ul className={styles.extras__list}>
                          {extras.map((extra) => {
                            return (
                              <li
                                key={extra.extraId}
                                className={styles.extras__item}
                              >
                                <span className={styles.extras__name}>
                                  {extra.name}
                                  {extra.amount > 1 && ` × ${extra.amount}`}
                                </span>
                                <span className={styles.extras__price}>
                                  {extra.total} {currency}
                                </span>
                                <Button
                                  danger
                                  isLinkStyle
                                  type="button"
                                  text="Remove"
                                  aria={`Remove ${extra.name} from ${item.roomType}`}
                                  onClick={() =>
                                    handleDeleteExtra(
                                      extra.extraId,
                                      item.itemId,
                                    )
                                  }
                                />
                              </li>
                            );
                          })}
                        </ul>
                      )}
                    </div>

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
              onClick={() => navigate("/checkout")}
              text="Continue to checkout"
            />
          </footer>
        </aside>
      </div>

      {addTarget && (
        <PopUpWindow
          wide
          onExit={() => setAddTargetId(null)}
          labelledBy="add-extras-title"
          describedBy="add-extras-text"
        >
          <div className={styles.menu}>
            <header className={styles.menu__header}>
              <h2 id="add-extras-title" className={styles.menu__title}>
                Add extras to {addTarget.roomType}
              </h2>
              <p id="add-extras-text" className={styles.menu__text}>
                {formatStay(addTarget.from, addTarget.nights)} · Added for all{" "}
                {addTarget.guests}{" "}
                {addTarget.guests === 1 ? "guest" : "guests"} in the room
              </p>
            </header>

            {isLoadingExtras && (
              <p className={styles.menu__note} role="status">
                Loading extras…
              </p>
            )}

            {extrasErr && (
              <p className={styles.menu__error} role="alert">
                {extrasErr}
              </p>
            )}

            {!isLoadingExtras &&
              !extrasErr &&
              addableCategories.length === 0 && (
                <p className={styles.menu__note}>
                  There are no more extras to add to this room.
                </p>
              )}

            {!isLoadingExtras &&
              addableCategories.map((category) => {
                const headingId = `extras-category-${category.categoryId}`;

                return (
                  <section
                    key={category.categoryId}
                    className={styles.category}
                    aria-labelledby={headingId}
                  >
                    <h3 id={headingId} className={styles.category__title}>
                      {category.category}
                    </h3>
                    <ul className={styles.category__list}>
                      {category.extras.map((extra) => {
                        return (
                          <li
                            key={extra.extraId}
                            className={styles.category__item}
                          >
                            <div className={styles.category__info}>
                              <span className={styles.category__name}>
                                {extra.name}
                              </span>
                              <span className={styles.category__price}>
                                {extra.price} {currency} per person{" "}
                                {extra.isPriceFixed ? "per stay" : "per night"}
                              </span>
                            </div>
                            <Button
                              type="button"
                              text="Add"
                              aria={`Add ${extra.name} to ${addTarget.roomType}`}
                              title={`Add ${extra.name}`}
                              onClick={() =>
                                handleAddExtra(
                                  extra.extraId,
                                  addTarget.itemId,
                                  addTarget.guests,
                                )
                              }
                            />
                          </li>
                        );
                      })}
                    </ul>
                  </section>
                );
              })}

            <footer className={styles.menu__actions}>
              <Button
                type="button"
                text="Done"
                aria="Close the extras menu"
                onClick={() => setAddTargetId(null)}
              />
            </footer>
          </div>
        </PopUpWindow>
      )}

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
