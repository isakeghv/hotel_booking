import styles from "./Button.module.css";

export default function Button({
  warning = false,
  danger = false,
  success = false,
  info = false,
  disabled = false,
  text,
  aria,
  title,
  children,
  onClick,
  type = "submit",
}) {
  const className = () => {
    const modifier = () => {
      if (warning) return "warning";
      if (danger) return "danger";
      if (success) return "success";
      if (info) return "info";
      return "primary";
    };

    return `button--${modifier()}`;
  };

  const ariaLabel = aria || text;

  if (!text && children)
    return (
      <button
        className={`${styles.button} ${styles[className()]}`}
        aria-label={ariaLabel}
        title={title}
        onClick={onClick}
        type={type}
      >
        {children}
      </button>
    );

  return (
    <button
      className={`${styles.button} ${styles[className()]}`}
      aria-label={aria}
      title={title}
      onClick={onClick}
      type={type}
    >
      {text}
    </button>
  );
}
