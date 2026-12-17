import styles from "./Button.module.css";
import { buttonVariant } from "./buttonVariant";

export default function Button({
  secondary = false,
  warning = false,
  danger = false,
  success = false,
  info = false,
  disabled = false,
  size = "m",
  text,
  aria,
  title,
  children,
  onClick,
  type = "submit",
}) {
  const variant = buttonVariant({
    secondary,
    warning,
    danger,
    success,
    info,
  });

  const className = [
    styles.button,
    styles[`button--${variant}`],
    styles[`button--${size}`],
  ].join(" ");

  return (
    <button
      className={className}
      aria-label={aria}
      title={title}
      onClick={onClick}
      type={type}
      disabled={disabled}
    >
      {!text && children && <>{children}</>}
      {text && !children && <>{text}</>}
    </button>
  );
}
