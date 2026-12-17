import { NavLink } from "react-router";
import styles from "../Button/Button.module.css";
import { buttonVariant } from "../Button/buttonVariant";

export default function LinkButton({
  secondary = false,
  warning = false,
  danger = false,
  success = false,
  info = false,
  size = "m",
  to,
  text,
  onClick,
}) {
  const variant = buttonVariant({
    secondary,
    warning,
    danger,
    success,
    info,
  });

  return (
    <NavLink
      to={to}
      title={`Go to ${text.toLowerCase()}`}
      end
      className={`${styles.button} ${styles[`button--${variant}`]} ${styles[`button--${size}`]}`}
      onClick={onClick}
    >
      {text}
    </NavLink>
  );
}
