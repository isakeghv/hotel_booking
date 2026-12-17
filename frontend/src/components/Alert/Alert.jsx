import StatusIcon from "../StatusIcon/StatusIcon";
import styles from "./Alert.module.css";

export default function Alert({ status = "danger", children }) {
  return (
    <p className={`${styles.alert} ${styles[`alert--${status}`]}`} role="alert">
      <StatusIcon status={status} className={styles.alert__icon} />
      <span className={styles.alert__text}>{children}</span>
    </p>
  );
}
