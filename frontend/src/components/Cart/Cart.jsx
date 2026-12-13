import { useEffect, useId, useState } from "react";
import styles from "./Cart.module.css";
import Button from "../Button/Button";

export default function Cart({ onNavigate, data }) {
  const [isOpen, setIsOpen] = useState(false);
  const [timeLeft, setTimeLeft] = useState(null);
  const containerId = useId();

  const cartCurrency = data?.currency;
  const items = data?.items?.filter((item) => !item.cancelled) ?? [];
  const isEmpty = items.length === 0;

  const formatExpiresIn = () => {
    const now = new Date();
    const exp = new Date(data?.expiresAt);

    const diffSeconds = Math.max(
      Math.floor((exp.getTime() - now.getTime()) / 1000),
      0,
    );

    const minutes = Math.floor(diffSeconds / 60);
    const seconds = diffSeconds % 60;

    const minText = minutes == 1 ? "minute" : "minutes";
    const secText = seconds == 1 ? "second" : "seconds";

    setTimeLeft({
      minutes: { text: minText, value: minutes },
      seconds: { text: secText, value: seconds },
    });
  };

  useEffect(() => {
    if (!data?.expiresAt) return;
    const interval = setInterval(() => formatExpiresIn(), 1000);
    return () => clearInterval(interval);
  }, [data?.expiresAt]);

  const formatStay = (from, nights) => {
    const start = new Date(from);
    const end = new Date(from);
    end.setDate(end.getDate() + nights);

    const options = { day: "numeric", month: "short" };
    return `${start.toLocaleDateString(undefined, options)} – ${end.toLocaleDateString(undefined, options)}`;
  };

  const handleNavigate = (path) => {
    setIsOpen(false);
    onNavigate?.(path);
  };

  const buttonLabel = isOpen ? "Close shopping cart" : "Open shopping cart";

  return (
    <div className={`${styles.cart} ${isOpen ? styles["cart--open"] : ""}`}>
      <button
        type="button"
        className={styles.cart__button}
        aria-label={buttonLabel}
        title={buttonLabel}
        aria-expanded={isOpen}
        aria-controls={containerId}
        onClick={() => setIsOpen((prev) => !prev)}
      >
        <svg
          className={styles.cart__icon}
          viewBox="0 0 24 24"
          aria-hidden="true"
          focusable="false"
        >
          <path d="M3 4h2l2.4 10.2a1 1 0 0 0 1 .8h8.9a1 1 0 0 0 1-.76L20 8H6.2" />
          <circle cx="9" cy="19.5" r="1.5" />
          <circle cx="17" cy="19.5" r="1.5" />
        </svg>
        {!isEmpty && (
          <span className={styles.cart__count} aria-hidden="true">
            {items.length}
          </span>
        )}
      </button>

      <section
        id={containerId}
        className={styles.cart__container}
        aria-label="Shopping cart"
      >
        <header className={styles.cart__header}>
          <p className={styles.cart__headline}>Shopping cart</p>
          {!isEmpty && timeLeft && (
            <p className={styles.cart__expiration}>
              Expires in {timeLeft.minutes.value} {timeLeft.minutes.text},{" "}
              {timeLeft.seconds.value} {timeLeft.seconds.text}
            </p>
          )}
        </header>

        {isEmpty && <p className={styles.cart__empty}>Your cart is empty</p>}

        {!isEmpty && (
          <ul className={styles.cart__list}>
            {items.map((item) => {
              const extras = item.extras?.filter((extra) => !extra.cancelled);

              return (
                <li key={item.itemId} className={styles.item}>
                  {item.image?.filePath && (
                    <img
                      src={item.image.filePath}
                      alt={item.image.altText ?? ""}
                      className={styles.item__img}
                    />
                  )}
                  <div className={styles.item__content}>
                    <div className={styles.item__top}>
                      <p className={styles.item__title}>{item.roomType}</p>
                      <span className={styles.item__price}>
                        {item.price} {cartCurrency}
                      </span>
                    </div>
                    {item.variant && (
                      <p className={styles.item__variant}>{item.variant}</p>
                    )}
                    <p className={styles.item__stay}>
                      {formatStay(item.from, item.nights)} · {item.nights}{" "}
                      {item.nights === 1 ? "night" : "nights"}
                    </p>
                    {extras?.length > 0 && (
                      <ul className={styles.extras}>
                        {extras.map((extra) => {
                          return (
                            <li
                              key={extra.extraId}
                              className={styles.extras__item}
                            >
                              <span>
                                {extra.name}
                                {extra.amount > 1 && ` × ${extra.amount}`}
                              </span>
                              <span>
                                {extra.price} {cartCurrency}
                              </span>
                            </li>
                          );
                        })}
                      </ul>
                    )}
                  </div>
                </li>
              );
            })}
          </ul>
        )}

        {!isEmpty && (
          <p className={styles.cart__total}>
            <span>Total</span>
            <span className={styles.cart__amount}>
              {data?.total} {cartCurrency}
            </span>
          </p>
        )}

        <footer className={styles.cart__footer}>
          {!isEmpty && (
            <>
              <Button
                isLinkStyle
                type="button"
                text="Open and modify cart"
                aria="Open and modify cart"
                onClick={() => handleNavigate(`/cart`)}
              />
              <Button
                isLinkStyle
                type="button"
                text="Go to checkout"
                aria="Go to checkout"
                onClick={() => handleNavigate(`/checkout`)}
              />
            </>
          )}
        </footer>
      </section>
    </div>
  );
}
