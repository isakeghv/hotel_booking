import styles from "./CancelledBy.module.css";
import { cancelledByOptions } from "./cancelledByOptions";

export default function CancelledBy({ by, at }) {
  const origin = cancelledByOptions[by?.toLowerCase()];

  return (
    <p className={styles.cancellation}>
      {origin && (
        <svg
          className={styles.cancellation__icon}
          viewBox="0 0 24 24"
          aria-hidden="true"
          focusable="false"
        >
          {origin.icon}
        </svg>
      )}
      <span>
        Cancelled by{" "}
        <span className={styles.cancellation__actor}>
          {origin?.label ?? "unknown"}
        </span>
        {at && `, ${at}`}
      </span>
    </p>
  );
}
