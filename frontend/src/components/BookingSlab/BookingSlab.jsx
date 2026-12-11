import { useState } from "react";
import styles from "./BookingSlab.module.css";

export default function BookingSlab({ booking, onClick }) {
  const [mouseOver, setMouseOver] = useState(false);
  const formattedDate = (booking) => {
    const from = new Date(booking.from);
    const to = new Date(booking.to);

    const fromDay = from.toLocaleDateString(undefined, { dateStyle: "medium" });
    const toDay = to.toLocaleDateString(undefined, { dateStyle: "medium" });

    return `${fromDay} - ${toDay}`;
  };

  return (
    <div
      className={`${styles.booking__container} ${mouseOver ? styles["booking__container--active"] : ""}`}
    >
      <img
        src={booking?.image?.filePath}
        alt={booking?.image?.altText}
        className={styles.booking__img}
      />
      <div className={styles.booking__content}>
        <div className={styles.booking__dates}>
          <p className={styles.booking__date}>Date: {formattedDate(booking)}</p>
          <p className={styles.booking__nights}>Nights: {booking?.nights}</p>
        </div>
        <div className={styles.booking__info}>
          <p className={styles.booking__rooms}>Rooms: {booking?.rooms}</p>
          <p className={styles.booking__price}>
            Price: {booking?.total}
            {booking?.currency}
          </p>
        </div>
      </div>

      <button
        className={styles.booking__button}
        onMouseOver={() => setMouseOver(true)}
        onMouseLeave={() => setMouseOver(false)}
        onClick={() => onClick(booking.bookingId)}
        aria-label={`Open booking`}
      ></button>
    </div>
  );
}
