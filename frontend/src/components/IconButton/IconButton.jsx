import buttonStyles from "../Button/Button.module.css";
import { buttonVariant } from "../Button/buttonVariant";
import styles from "./IconButton.module.css";

export default function IconButton({
  secondary = false,
  warning = false,
  danger = false,
  success = false,
  info = false,
  label,
  expanded,
  controls,
  children,
  onClick,
}) {
  const variant = buttonVariant({ secondary, warning, danger, success, info });

  return (
    <button
      type="button"
      className={`${buttonStyles.button} ${buttonStyles[`button--${variant}`]} ${styles.icon}`}
      aria-label={label}
      title={label}
      aria-expanded={expanded}
      aria-controls={controls}
      onClick={onClick}
    >
      {children}
    </button>
  );
}
