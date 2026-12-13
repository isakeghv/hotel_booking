import { useId, useState } from "react";
import Button from "../Button/Button";
import styles from "./CustomerSearchResultSlab.module.css";
import { NavLink } from "react-router";

export default function CustomerSearchResultSlab({
  roomType,
  onClick,
  children,
  onNavigate
}) {
  const [isOpen, setIsOpen] = useState(false);
  const headingId = useId();
  const detailsId = useId();

  const handleToggle = () => {
    const nextIsOpen = !isOpen;
    setIsOpen(nextIsOpen);
    onClick?.(roomType?.roomTypeId);
  };

  const beds = roomType?.beds
    ?.map((bed) => `${bed.amount} × ${bed.name}`)
    .join(", ");

  const description = roomType?.description;
  const hasDescription =
    description?.title || description?.information?.length > 0;

  return (
    <article className={styles.slab} aria-labelledby={headingId}>
      {roomType?.image?.filePath && (
        <img
          src={roomType.image.filePath}
          alt={roomType.image.altText ?? ""}
          className={styles.slab__img}
        />
      )}

      <div className={styles.slab__info}>
        <h2 id={headingId} className={styles.slab__title}>
          {roomType?.name}
        </h2>

        <dl className={styles.slab__facts}>
          <div className={styles.slab__fact}>
            <dt>Guests</dt>
            <dd>Up to {roomType?.capacity}</dd>
          </div>
          {beds && (
            <div className={styles.slab__fact}>
              <dt>Beds</dt>
              <dd>{beds}</dd>
            </div>
          )}
          <div className={styles.slab__fact}>
            <dt>Nights</dt>
            <dd>{roomType?.nights}</dd>
          </div>
          <div className={styles.slab__fact}>
            <dt>Available</dt>
            <dd>
              {roomType?.availableRooms}{" "}
              {roomType?.availableRooms === 1 ? "room" : "rooms"}
            </dd>
          </div>
        </dl>
      </div>

      <dl className={styles.slab__prices}>
        <div
          className={`${styles.slab__price} ${styles["slab__price--night"]}`}
        >
          <dt>Per night</dt>
          <dd>
            from {roomType?.pricePerNight} {roomType?.currency}
          </dd>
        </div>
        <div className={`${styles.slab__price} ${styles["slab__price--room"]}`}>
          <dt>Per room</dt>
          <dd>
            from {roomType?.totalPerRoom} {roomType?.currency}
          </dd>
        </div>
        <div
          className={`${styles.slab__price} ${styles["slab__price--total"]}`}
        >
          <dt>Total</dt>
          <dd>
            from {roomType?.total} {roomType?.currency}
          </dd>
        </div>
      </dl>

      <div className={styles.slab__actions}>
        <Button
          text="View room-details"
          onClick={() => onNavigate(roomType?.roomTypeId)}
          aria="View room-details"
          isLinkStyle
        />
        <Button
          danger={isOpen}
          type="button"
          text={isOpen ? "Hide booking-options" : "Show booking-options"}
          aria={`${isOpen ? "Hide" : "Show"} options for ${roomType?.name}`}
          onClick={handleToggle}
        />
      </div>

      {isOpen && (
        <section
          id={detailsId}
          className={styles.slab__details}
          aria-label={`Details for ${roomType?.name}`}
        >
          {hasDescription && (
            <div className={styles.slab__description}>
              {description.title && (
                <h3 className={styles["slab__description-title"]}>
                  {description.title}
                </h3>
              )}
              {description.information?.map((text, i) => {
                return (
                  <p key={i} className={styles["slab__description-text"]}>
                    {text}
                  </p>
                );
              })}
            </div>
          )}
          {children}
        </section>
      )}
    </article>
  );
}
