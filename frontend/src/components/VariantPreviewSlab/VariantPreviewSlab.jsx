import { useId } from "react";
import Button from "../Button/Button";
import styles from "./VariantPreviewSlab.module.css";

export default function VariantPreviewSlab({
  variant,
  currency,
  buttonText = "Select",
  onClick,
  canSelect
}) {
  const headingId = useId();

  const description = variant?.description;

  return (
    <article className={styles.variant} aria-labelledby={headingId}>
      <div className={styles.variant__info}>
        <h4 id={headingId} className={styles.variant__title}>
          {variant?.name}
        </h4>
        <div className={styles.description}>
          <h3 className={styles.description__title}>
            {description?.title || "Description"}
          </h3>
          {(!description?.information || !description?.information.length) && (
            <p className={styles.description__text}>
              Description is currently not available
            </p>
          )}
          {description?.information?.map((text, i) => {
            return (
              <p key={i} className={styles.description__text}>
                {text}
              </p>
            );
          })}
        </div>
      </div>

      <div className={styles.variant__side}>
        <dl className={styles.prices}>
          <div
            className={`${styles.prices__row} ${styles["prices__row--night"]}`}
          >
            <dt>Per night</dt>
            <dd>
              {variant?.pricePerNight} {currency}
            </dd>
          </div>
          <div
            className={`${styles.prices__row} ${styles["prices__row--total"]}`}
          >
            <dt>Total</dt>
            <dd>
              {variant?.total} {currency}
            </dd>
          </div>
        </dl>

        {canSelect && <Button
          type="button"
          text={buttonText}
          aria={`${buttonText} ${variant?.name}`}
          onClick={() => onClick?.(variant?.variantId)}
        />}
        {!canSelect && <p className={styles.variant__paragraph}>Sign in to select</p>}
      </div>
    </article>
  );
}
