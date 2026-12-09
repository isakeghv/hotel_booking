import { Link, NavLink } from "react-router";
import styles from "./LinkButton.module.css";

export default function LinkButton({
  warning = false,
  danger = false,
  success = false,
  info = false,
  disabled = false,
  to,
  text,
}) {
  const className = () => {
    const modifier = () => {
      if (warning) return "warning";
      if (danger) return "danger";
      if (success) return "success";
      if (info) return "info";
      return "primary";
    };

    return `link--${modifier()}`;
  };

  return (
    <NavLink
      to={to}
      title={`Go to ${text.toLowerCase()}`}
      aria-label={`Go to ${text.toLowerCase()}`}
      end
      className={`${styles.link} ${styles[className()]}`}
      onClick={() => setMenuOpen(false)}
    >
      {text}
    </NavLink>
  );
}
