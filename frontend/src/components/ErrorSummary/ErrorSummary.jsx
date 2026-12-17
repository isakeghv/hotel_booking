import StatusIcon from "../StatusIcon/StatusIcon";
import styles from "./ErrorSummary.module.css";

export default function ErrorSummary({ ref, title, errors = [] }) {
  return (
    <div
      ref={ref}
      className={styles.summary}
      role="alert"
      tabIndex={-1}
      aria-labelledby="error-summary-title"
    >
      <p id="error-summary-title" className={styles.summary__title}>
        <StatusIcon status="danger" className={styles.summary__icon} />
        {title}
      </p>
      <ul className={styles.summary__list}>
        {errors.map((error) => {
          return (
            <li key={error.id ?? error.message}>
              {error.id ? (
                <a href={`#${error.id}`} className={styles.summary__link}>
                  {error.message}
                </a>
              ) : (
                error.message
              )}
            </li>
          );
        })}
      </ul>
    </div>
  );
}
