import Button from "../Button/Button";
import styles from "./AddonPicker.module.css";

export default function AddonPicker({
  item,
  position,
  count,
  extras = [],
  currency,
  limits = {},
  added = {},
  savingId,
  errMsg,
  onAdd,
  onNext,
}) {
  const isLast = position === count;
  const categories = extras.filter((category) => category.extras?.length > 0);

  const peopleText = (amount) => (amount === 1 ? "person" : "people");

  const formatStay = (from, nights) => {
    const start = new Date(from);
    const end = new Date(from);
    end.setDate(end.getDate() + nights);

    const options = { weekday: "short", day: "numeric", month: "short" };
    return `${start.toLocaleDateString(undefined, options)} – ${end.toLocaleDateString(undefined, options)}`;
  };

  const handleAdd = (extraId, amount) => {
    if (savingId) return;
    onAdd?.(extraId, amount);
  };

  return (
    <div className={styles.picker} aria-busy={Boolean(savingId)}>
      <header className={styles.picker__header}>
        <p className={styles.picker__step}>
          Room {position} of {count}
        </p>
        <h2 id="addon-title" className={styles.picker__title}>
          Add-ons for {item?.roomType}
        </h2>
        <p id="addon-text" className={styles.picker__room}>
          {item?.variant && `${item.variant} · `}
          {formatStay(item?.from, item?.nights)}
        </p>
      </header>

      {categories.length === 0 && (
        <p className={styles.picker__empty}>
          There are no add-ons available for this room.
        </p>
      )}

      {categories.map((category) => {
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
                const addedAmount = added[extra.extraId];
                const limit = Math.max(limits[extra.extraId] ?? 0, 0);
                const choices = Array.from({ length: limit }, (_, i) => i + 1);
                const isSaving = savingId === extra.extraId;

                return (
                  <li
                    key={extra.extraId}
                    className={`${styles.addons__item} ${addedAmount ? styles["addons__item--added"] : ""}`}
                  >
                    <div className={styles.addons__info}>
                      <span className={styles.addons__name}>{extra.name}</span>
                      <span className={styles.addons__price}>
                        {extra.price} {currency}{" "}
                        {extra.isPriceFixed ? "per stay" : "per night"}
                      </span>
                    </div>

                    {addedAmount && (
                      <p className={styles.addons__status}>
                        <svg
                          className={styles.addons__icon}
                          viewBox="0 0 24 24"
                          aria-hidden="true"
                          focusable="false"
                        >
                          <path d="M5 12.5l4.5 4.5L19 7.5" />
                        </svg>
                        Added for {addedAmount} {peopleText(addedAmount)}
                      </p>
                    )}

                    {!addedAmount && isSaving && (
                      <p className={styles.addons__note} role="status">
                        Adding…
                      </p>
                    )}

                    {!addedAmount && !isSaving && choices.length === 0 && (
                      <p className={styles.addons__note}>
                        Already added for all guests in this booking
                      </p>
                    )}

                    {!addedAmount && !isSaving && choices.length > 0 && (
                      <div
                        className={styles.choices}
                        role="group"
                        aria-label={`Add ${extra.name} for`}
                      >
                        <span className={styles.choices__label} aria-hidden="true">
                          Add for
                        </span>
                        <div className={styles.choices__list}>
                          {choices.map((amount) => {
                            return (
                              <Button
                                key={amount}
                                type="button"
                                text={String(amount)}
                                aria={`Add ${extra.name} for ${amount} ${peopleText(amount)}`}
                                title={`Add for ${amount} ${peopleText(amount)}`}
                                onClick={() => handleAdd(extra.extraId, amount)}
                              />
                            );
                          })}
                        </div>
                      </div>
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
          text={isLast ? "Done" : "Next room"}
          aria={isLast ? "Done adding add-ons" : "Go to the next room"}
          onClick={onNext}
        />
      </footer>
    </div>
  );
}
