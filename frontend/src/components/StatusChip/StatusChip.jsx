import StatusIcon from "../StatusIcon/StatusIcon";
import styles from "./StatusChip.module.css";

export default function StatusChip({ status = "neutral", text }) {
  return (
    <span className={`${styles.chip} ${styles[`chip--${status}`]}`}>
      <StatusIcon status={status} className={styles.chip__icon} />
      {text}
    </span>
  );
}
