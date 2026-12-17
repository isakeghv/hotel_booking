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
  isLinkStyle = false,
  icon = false,
}) {
  const className = (main) => {
    const modifier = () => {
      if (warning) return "warning";
      if (danger) return "danger";
      if (success) return "success";
      if (info) return "info";
      return "primary";
    };

    return `${main}--${modifier()}`;
  };

  const ariaLabel = aria || text;

  if (isLinkStyle)
    return (
      <button
        className={`${styles.link} ${styles[className("link")]}`}
        aria-label={aria}
        title={title}
        onClick={onClick}
        type={type}
      >
        {text}
      </button>
    );

  return (
    <button
      className={`${styles.button} ${styles[className("button")]} ${icon ? styles["button--icon"] : ""}`}
      aria-label={aria}
      title={title}
      onClick={onClick}
      type={type}
    >
      {!text && children && <>{children}</>}
      {text && !children && <>{text}</>}
    </button>
  );
}
