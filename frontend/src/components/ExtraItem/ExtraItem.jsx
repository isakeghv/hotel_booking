import Button from "../Button/Button";
import styles from "./ExtraItem.module.css";

export default function ExtraItem({
  extra,
  currency,
  canCancel = false,
  showAmount = true,
  onCancel,
}) {
  const hasAmount = showAmount && extra?.amount != null;
  const hasPrice = extra?.price != null;

  return (
    <li
      className={`${styles.extra} ${extra?.cancelled ? styles["extra--cancelled"] : ""}`}
    >
      <span className={styles.extra__name}>
        {extra?.name}
        {hasAmount && (
          <span className={styles.extra__amount}> × {extra.amount}</span>
        )}
      </span>

      {hasPrice && (
        <span className={styles.extra__price}>
          {extra.price} {currency}
        </span>
      )}

      {extra?.cancelled && (
        <span className={styles.extra__badge}>Cancelled</span>
      )}

      {canCancel && !extra?.cancelled && (
        <Button
          danger
          type="button"
          text="Cancel"
          aria={`Cancel ${extra?.name}`}
          onClick={() => onCancel(extra)}
        />
      )}
    </li>
  );
}
