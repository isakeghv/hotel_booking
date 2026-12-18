import styles from "./RoomTypeCard.module.css";

export default function RoomTypeCard({ roomType, onClick }) {
  return (
    <article className={styles.card}>
      {roomType?.image && (
        <img
          src={roomType.image.filePath}
          alt={roomType.image.altText}
          className={styles.card__img}
        />
      )}
      <div className={styles.card__content}>
        <h2 className={styles.card__title}>
          <button
            type="button"
            className={styles.card__button}
            onClick={() => onClick(roomType.roomTypeId)}
          >
            {roomType?.name}
          </button>
        </h2>
        <p className={styles.card__capacity}>
          Sleeps {roomType?.capacity}{" "}
          {roomType?.capacity === 1 ? "guest" : "guests"}
        </p>
        <p className={styles.price}>
          <span className={styles.price__amount}>
            {roomType?.pricePerNight} {roomType?.currency}
          </span>{" "}
          <span className={styles.price__unit}>per night</span>
        </p>
      </div>
    </article>
  );
}
