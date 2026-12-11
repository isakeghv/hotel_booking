import { useId } from "react";
import styles from "./BookingItemSlab.module.css";

export default function BookingItemSlab({ item, position, currency, onClick }) {
  const headingId = useId();

  const formattedDate = (item) => {
    const from = new Date(item.from);
    const to = new Date(item.from);
    to.setDate(to.getDate() + item.nights);

    const fromDay = from.toLocaleDateString(undefined, { dateStyle: "medium" });
    const toDay = to.toLocaleDateString(undefined, { dateStyle: "medium" });

    return `${fromDay} - ${toDay}`;
  };

  return (
    <article
      className={`${styles.item} ${item?.cancelled ? styles["item--cancelled"] : ""}`}
      aria-labelledby={headingId}
    >
      {item?.image?.filePath && (
        <img
          src={item?.image?.filePath}
          alt={item?.image?.altText ?? ""}
          className={styles.item__img}
        />
      )}

      <div className={styles.item__content}>
        <header className={styles.item__header}>
          <h3 id={headingId} className={styles.item__title}>
            <button
              type="button"
              className={styles.item__button}
              onClick={() => onClick(item.itemId)}
              aria-label={`Open room ${position}: ${item?.roomType}`}
            >
              {position}. {item?.roomType}
            </button>
          </h3>
          {item?.cancelled && (
            <span className={styles.item__badge}>Cancelled</span>
          )}
        </header>

        <p className={styles.item__variant}>{item?.variant}</p>

        <dl className={styles.item__details}>
          <div className={styles.item__detail}>
            <dt>Date</dt>
            <dd>{formattedDate(item)}</dd>
          </div>
          <div className={styles.item__detail}>
            <dt>Nights</dt>
            <dd>{item?.nights}</dd>
          </div>
          <div className={styles.item__detail}>
            <dt>Price</dt>
            <dd>
              {item?.price} {currency}
            </dd>
          </div>
        </dl>

        {item?.extras?.length > 0 && (
          <section
            className={styles.extras}
            aria-label={`Extras for ${item?.roomType}`}
          >
            <h4 className={styles.extras__title}>Extras</h4>
            <ul className={styles.extras__list}>
              {item.extras.map((extra, i) => {
                return (
                  <li
                    key={i}
                    className={`${styles.extras__item} ${extra?.cancelled ? styles["extras__item--cancelled"] : ""}`}
                  >
                    <span className={styles.extras__name}>
                      {extra?.name} × {extra?.amount}
                    </span>
                    <span className={styles.extras__price}>
                      {extra?.price} {currency}
                    </span>
                    {extra?.cancelled && (
                      <span className={styles.extras__badge}>Cancelled</span>
                    )}
                  </li>
                );
              })}
            </ul>
          </section>
        )}
      </div>
    </article>
  );
}
