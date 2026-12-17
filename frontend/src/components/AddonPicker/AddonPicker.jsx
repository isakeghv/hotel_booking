import Button from "../Button/Button";
import styles from "./AddonPicker.module.css";

export default function AddonPicker({
  items = [],
  addons = [],
  currency,
  addedIds = [],
  savingId,
  errMsg,
  onAdd,
  onDone,
}) {
  const firstItem = items[0];
  const roomCount = items.length;
  const guestCount = items.reduce((sum, item) => sum + (item.guests ?? 0), 0);

  const formatStay = (from, nights) => {
    const start = new Date(from);
    const end = new Date(from);
    end.setDate(end.getDate() + nights);

    const options = { weekday: "short", day: "numeric", month: "short" };
    return `${start.toLocaleDateString(undefined, options)} – ${end.toLocaleDateString(undefined, options)}`;
  };

  const handleAdd = (extraId) => {
    if (savingId) return;
    onAdd?.(extraId);
  };

  return (
    <div className={styles.picker} aria-busy={Boolean(savingId)}>
      <header className={styles.picker__header}>
        <h2 id="addon-title" className={styles.picker__title}>
          Add-ons for {firstItem?.roomType}
        </h2>
        {firstItem && (
          <p id="addon-text" className={styles.picker__room}>
            {firstItem.variant && `${firstItem.variant} · `}
            {formatStay(firstItem.from, firstItem.nights)} · {roomCount}{" "}
            {roomCount === 1 ? "room" : "rooms"}, {guestCount}{" "}
            {guestCount === 1 ? "guest" : "guests"}
          </p>
        )}
        <p className={styles.picker__hint}>
          Add-ons are added for every guest in the{" "}
          {roomCount === 1 ? "room" : "rooms"}.
        </p>
      </header>

      {addons.map((category) => {
        const headingId = `addon-category-${category.categoryId}`;

        return (
          <section
            key={category.categoryId}
            className={styles.category}
            aria-labelledby={headingId}
          >
            <h3 id={headingId} className={styles.category__title}>
              {category.category}
            </h3>
            <ul className={styles.addons}>
              {category.extras.map((extra) => {
                const isAdded = addedIds.includes(extra.extraId);
                const isSaving = savingId === extra.extraId;

                return (
                  <li
                    key={extra.extraId}
                    className={`${styles.addons__item} ${isAdded ? styles["addons__item--added"] : ""}`}
                  >
                    <div className={styles.addons__info}>
                      <span className={styles.addons__name}>{extra.name}</span>
                      <span className={styles.addons__price}>
                        {extra.price} {currency} per person{" "}
                        {extra.isPriceFixed ? "per stay" : "per night"}
                      </span>
                      {!extra.isPriceFixed && (
                        <span className={styles.addons__total}>
                          {extra.total} {currency} per person for the stay
                        </span>
                      )}
                    </div>

                    {isAdded && (
                      <p className={styles.addons__status}>
                        <svg
                          className={styles.addons__icon}
                          viewBox="0 0 24 24"
                          aria-hidden="true"
                          focusable="false"
                        >
                          <path d="M5 12.5l4.5 4.5L19 7.5" />
                        </svg>
                        Added
                      </p>
                    )}

                    {!isAdded && isSaving && (
                      <p className={styles.addons__note} role="status">
                        Adding…
                      </p>
                    )}

                    {!isAdded && !isSaving && (
                      <Button
                        type="button"
                        text="Add"
                        aria={`Add ${extra.name}`}
                        title={`Add ${extra.name}`}
                        onClick={() => handleAdd(extra.extraId)}
                      />
                    )}
                  </li>
                );
              })}
            </ul>
          </section>
        );
      })}

      {errMsg && (
        <p className={styles.picker__error} role="alert">
          {errMsg}
        </p>
      )}

      <footer className={styles.picker__actions}>
        <Button
          type="button"
          text="Done"
          aria="Done adding add-ons"
          onClick={onDone}
        />
      </footer>
    </div>
  );
}
